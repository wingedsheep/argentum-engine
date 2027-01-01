package com.wingedsheep.gameserver.handler

import com.wingedsheep.gameserver.protocol.ServerMessage
import com.wingedsheep.gameserver.session.SessionRegistry
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlin.concurrent.thread
import org.springframework.web.socket.TextMessage
import org.springframework.web.socket.WebSocketSession

class MessageSenderTest : FunSpec({

    test("an update that had to wait for its turn carries the state of when it is sent") {
        val registry = SessionRegistry()
        val sent = mutableListOf<String>()
        val socket = mockk<WebSocketSession>(relaxed = true) {
            every { id } returns "ws-1"
            every { isOpen } returns true
            val message = slot<TextMessage>()
            every { sendMessage(capture(message)) } answers { sent += message.captured.payload }
        }
        var lobby = "one player"
        val waiting = synchronized(registry.getSessionLock("ws-1")) {
            val waiting = thread { MessageSender(registry).sendLatest(socket) { ServerMessage.LobbyCreated(lobby) } }
            while (waiting.state != Thread.State.BLOCKED) Thread.sleep(1)
            lobby = "two players"
            waiting
        }
        waiting.join()

        sent.size shouldBe 1
        sent.single() shouldContain "two players"
    }
})
