//package com.ooredoo_robot_app.data.remote.web_socket
//
//import com.ooredoo_robot_app.data.remote.web_socket.repository_impl.WebSocketRepositoryImpl
//import com.ooredoo_robot_app.domain.remote.web_socket.WebSocketConnectionStatus
//import com.ooredoo_robot_app.domain.remote.web_socket.WebSocketEvent
//import kotlinx.coroutines.flow.Flow
//import kotlinx.coroutines.flow.MutableSharedFlow
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.flow.first
//import kotlinx.coroutines.runBlocking
//import org.junit.Assert.assertEquals
//import org.junit.Assert.assertFalse
//import org.junit.Assert.assertTrue
//import org.junit.Test
//
//class WebSocketRepositoryImplTest {
//    private val dataSource = FakeWebSocketDataSource()
//    private val repository = WebSocketRepositoryImpl(dataSource)
//
//    @Test
//    fun delegatesConnectionAndDisconnection() {
//        repository.connect("wss://example.test/socket")
//        repository.disconnect()
//
//        assertEquals("wss://example.test/socket", dataSource.connectedUrl)
//        assertTrue(dataSource.disconnected)
//    }
//
//    @Test
//    fun returnsMessageSendSuccessAndFailure() {
//        dataSource.sendResult = true
//        assertTrue(repository.sendMessage("hello"))
//
//        dataSource.sendResult = false
//        assertFalse(repository.sendMessage("hello"))
//    }
//
//    @Test
//    fun exposesConnectionStatusAndEvents() = runBlocking {
//        val status = WebSocketConnectionStatus.CONNECTED
//        val event = WebSocketEvent.MessageReceived("hello")
//
//        dataSource.status.value = status
//        dataSource.eventFlow.emit(event)
//
//        assertEquals(status, repository.connectionStatus.value)
//        assertEquals(event, repository.events.first())
//    }
//
//    private class FakeWebSocketDataSource : WebSocketDataSource {
//        val status = MutableStateFlow(WebSocketConnectionStatus.DISCONNECTED)
//        val eventFlow = MutableSharedFlow<WebSocketEvent>(replay = 1)
//        var connectedUrl: String? = null
//        var disconnected = false
//        var sendResult = false
//
//        override val connectionStatus: StateFlow<WebSocketConnectionStatus> = status
//        override val events: Flow<WebSocketEvent> = eventFlow
//
//        override fun connect(url: String) {
//            connectedUrl = url
//        }
//
//        override fun sendMessage(message: String): Boolean = sendResult
//
//        override fun disconnect() {
//            disconnected = true
//        }
//    }
//}
