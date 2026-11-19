package com.moneymong.moneymong.push

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ForegroundPushBusTest {
    private val message = PushMessage("T", "B", null)

    @Test
    fun `구독자가 없으면 deliver는 false`() {
        assertFalse(ForegroundPushBus().deliver(message))
    }

    @Test
    fun `구독 중이면 deliver는 true이고 메시지가 전달된다`() = runBlocking {
        val bus = ForegroundPushBus()
        var received: PushMessage? = null
        val job = launch(start = CoroutineStart.UNDISPATCHED) { received = bus.messages.first() }
        assertTrue(bus.deliver(message))
        job.join()
        assertEquals(message, received)
    }
}
