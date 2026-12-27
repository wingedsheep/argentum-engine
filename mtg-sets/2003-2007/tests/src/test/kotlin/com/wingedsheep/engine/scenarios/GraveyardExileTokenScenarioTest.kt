package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

/**
 * "If a **card** would be put into a graveyard, exile it instead" does not touch tokens: a token
 * goes to the graveyard first (CR 704.5d), so it still dies and Blood Artist still sees it.
 */
class GraveyardExileTokenScenarioTest : ScenarioTestBase() {

    init {
        test("Leyline of the Void exiles an opponent's creature card, but their token dies") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Leyline of the Void")
                .withCardOnBattlefield(1, "Blood Artist")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Savannah Lions", isToken = true)
                .withCardInHand(1, "Lightning Bolt")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .build()

            game.castSpell(1, "Lightning Bolt", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.isInExile(2, "Grizzly Bears") shouldBe true
            game.state.pendingDecision shouldBe null

            game.castSpell(1, "Shock", game.findPermanent("Savannah Lions")!!).error shouldBe null
            game.resolveStack()
            game.selectTargets(listOf(game.player2Id)).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 21
        }

        test("Yawgmoth's Agenda exiles your creature card, but your token dies") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Yawgmoth's Agenda")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Savannah Lions", isToken = true)
                .withCardOnBattlefield(2, "Blood Artist")
                .withCardInHand(1, "Pyroclasm")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .build()

            game.castSpell(1, "Pyroclasm").error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Grizzly Bears") shouldBe true
            // Blood Artist dies alongside them and sees itself and the token die, not the Bears.
            repeat(2) {
                game.selectTargets(listOf(game.player1Id)).error shouldBe null
            }
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 22
        }

        test("Forgotten Cellar exiles your creature card, but your token dies") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Walk-In Closet // Forgotten Cellar")
                .withCardInHand(1, "Pyroclasm")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Savannah Lions", isToken = true)
                .withCardOnBattlefield(2, "Blood Artist")
                .withLandsOnBattlefield(1, "Forest", 5)
                .withLandsOnBattlefield(1, "Mountain", 2)
                .build()

            val room = game.findCardsInHand(1, "Walk-In Closet // Forgotten Cellar").single()
            game.execute(CastSpell(game.player1Id, room, faceIndex = 1)).error shouldBe null
            game.resolveStack()

            game.castSpell(1, "Pyroclasm").error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Grizzly Bears") shouldBe true
            repeat(2) {
                game.selectTargets(listOf(game.player1Id)).error shouldBe null
            }
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 22
        }
    }
}
