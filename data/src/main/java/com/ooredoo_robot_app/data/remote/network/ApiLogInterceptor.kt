package com.ooredoo_robot_app.data.remote.network

import com.google.gson.JsonParser
import com.ooredoo_robot_app.logging.AppLog
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import okhttp3.Interceptor
import okhttp3.RequestBody
import okhttp3.Response
import okio.Buffer

/**
 * Writes every API call to the log screen: request, status, time and response. Headers are left out,
 * as they carry the subscription key.
 */
class ApiLogInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val call = "${request.method} ${request.url}"
        AppLog.d(TAG, "--> $call${request.body?.let { "\nRequest: ${it.asText()}" }.orEmpty()}")

        val startedAt = System.currentTimeMillis()
        val response = try {
            chain.proceed(request)
        } catch (e: IOException) {
            AppLog.e(TAG, "<-- FAILED $call\nReason: ${reasonOf(e)}\nDetail: ${detailOf(e)}")
            throw e
        }
        val time = System.currentTimeMillis() - startedAt
        // peekBody leaves the body in place for the converter
        val body = response.peekBody(MAX_CHARS.toLong()).string()
        val result = "${response.code} ${response.message} $call (${time} ms)"
        val failure = when {
            !response.isSuccessful -> reasonOf(response.code)
            isRejected(response) -> "The server answered, but reported that the request failed"
            else -> null
        }
        if (failure == null) {
            AppLog.d(TAG, "<-- $result\nResponse: $body")
        } else {
            val serverMessage = field(response, "message")?.let { "\nServer message: $it" }.orEmpty()
            AppLog.e(TAG, "<-- FAILED $result\nReason: $failure$serverMessage\nResponse: $body")
        }
        return response
    }

    /** The body has its own status, "Success": "False", also with a 200. */
    private fun isRejected(response: Response) = field(response, "success").equals("false", ignoreCase = true)

    /** A top level value of a JSON body, whatever the case of its name; null if there is none. */
    private fun field(response: Response, name: String): String? = runCatching {
        JsonParser.parseString(response.peekBody(MAX_PARSED_BYTES).string()).asJsonObject.entrySet()
            .firstOrNull { it.key.equals(name, ignoreCase = true) }?.value?.asString
    }.getOrNull()

    private fun reasonOf(code: Int) = when (code) {
        400 -> "Bad request: the server rejected the parameters or the body"
        401 -> "Unauthorized: the subscription key is missing or wrong"
        403 -> "Forbidden: no access to this API, or the network is blocked"
        404 -> "Not found: check the base URL and the path"
        408 -> "The server timed out waiting for the request"
        429 -> "Too many requests: the rate limit or quota is used up"
        500 -> "Server error: the backend failed while handling the request"
        502, 503, 504 -> "The backend is unavailable or the gateway cannot reach it"
        else -> "HTTP error $code"
    }

    private fun reasonOf(e: IOException) = when (e) {
        is UnknownHostException -> "Host not found: no internet, or a DNS or VPN problem"
        is SocketTimeoutException -> "Timed out: the server did not answer in time"
        is ConnectException -> "Could not connect: server down, wrong address or blocked by a firewall"
        is SSLException -> "Secure connection failed: check the certificate, network security config and device date"
        else -> "Network error, or the call was cancelled"
    }

    /** The exception and its root cause, which names the real problem for certificate errors. */
    private fun detailOf(e: Throwable): String {
        val root = generateSequence(e) { it.cause }.last()
        val detail = "${e.javaClass.simpleName}: ${e.message}"
        return if (root === e) detail else "$detail; caused by ${root.javaClass.simpleName}: ${root.message}"
    }

    private fun RequestBody.asText(): String {
        val buffer = Buffer()
        writeTo(buffer)
        return buffer.readUtf8().take(MAX_CHARS)
    }

    private companion object {
        const val TAG = "Api"

        // Long bodies are cut: Logcat and the log screen are for reading, not for storing them
        const val MAX_CHARS = 4_000
        const val MAX_PARSED_BYTES = 1_000_000L
    }
}
