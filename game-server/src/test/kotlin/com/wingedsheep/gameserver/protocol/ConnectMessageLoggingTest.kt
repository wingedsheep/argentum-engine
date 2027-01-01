package com.wingedsheep.gameserver.protocol

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/** Every incoming message is logged through `toString`, so a connect must not print its credentials. */
class ConnectMessageLoggingTest : FunSpec({

    test("a connect message prints neither the account token nor the whole reconnect token") {
        val message = ClientMessage.Connect(
            playerName = "Alice",
            token = "0123456789abcdef",
            authToken = "account-secret",
            connectionId = "tab-1",
            gameSessionId = "game-1",
        )

        message.toString() shouldBe "Connect(playerName=Alice, token=01234567..., authToken=<redacted>, " +
            "connectionId=tab-1, gameSessionId=game-1)"
    }

    test("a connect message without tokens says so") {
        ClientMessage.Connect(playerName = "Alice").toString() shouldBe
            "Connect(playerName=Alice, token=null, authToken=null, connectionId=null, gameSessionId=null)"
    }
})
