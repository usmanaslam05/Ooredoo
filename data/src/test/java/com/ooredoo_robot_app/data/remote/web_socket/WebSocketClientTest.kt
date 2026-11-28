//package com.ooredoo_robot_app.data.remote.web_socket
//
//import com.ooredoo_robot_app.data.remote.web_socket_copy.core.WebSocketClient
//import com.ooredoo_robot_app.domain.remote.web_socket.WebSocketConnectionStatus
//import kotlinx.coroutines.CoroutineStart
//import kotlinx.coroutines.async
//import kotlinx.coroutines.flow.first
//import kotlinx.coroutines.runBlocking
//import okhttp3.OkHttpClient
//import org.junit.Assert.assertEquals
//import org.junit.Assert.assertFalse
//import org.junit.Assert.assertTrue
//import org.junit.Test
//
//class WebSocketClientTest {
//    @Test
//    fun invalidUrlMarksConnectionFailedAndEmitsError() = runBlocking {
//        val client = WebSocketClient(OkHttpClient())
//        val errorEvent = async(start = CoroutineStart.UNDISPATCHED) {
//            client.events.first()
//        }
//
//        client.connect("not a websocket url")
//
//        assertEquals(WebSocketConnectionStatus.FAILED, client.connectionStatus.value)
//        assertTrue(errorEvent.await() is WebSocketEvent.Error)
//    }
//
//    @Test
//    fun sendingWhileDisconnectedReturnsFailureAndEmitsError() = runBlocking {
//        val client = WebSocketClient(OkHttpClient())
//        val errorEvent = async(start = CoroutineStart.UNDISPATCHED) {
//            client.events.first()
//        }
//
//        assertFalse(client.sendMessage("hello"))
//        assertTrue(errorEvent.await() is WebSocketEvent.Error)
//    }
//}
