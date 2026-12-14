package com.ooredoo_robot_app.data.remote.base

import com.google.gson.annotations.SerializedName

/** Wrapper every API response comes in; [data] is the screen specific content. */
data class BaseResponseData<T>(
    // the B2B APIs send the same keys in lower case
    @SerializedName("Success", alternate = ["success"]) val success: String?,
    @SerializedName("Message", alternate = ["message"]) val message: String?,
    @SerializedName("StatusCode", alternate = ["statusCode"]) val statusCode: String?,
    @SerializedName("Count", alternate = ["count"]) val count: String?,
    @SerializedName("Data", alternate = ["data"]) val data: T?
) {
    /** The body has its own status, "Success": "True". */
    val isSuccess: Boolean get() = success.equals("true", ignoreCase = true)
}
