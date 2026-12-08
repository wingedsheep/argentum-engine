package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Kaleidostone (CON) — "When this artifact enters, draw a card. {5}, {T}, Sacrifice this
 * artifact: Add {W}{U}{B}{R}{G}."
 */
class KaleidostoneScenarioTest : ScenarioTestBase() {
    init {
        test("entering draws a card") {
            var builder = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Kaleidostone")
                .withLandsOnBattlefield(1, "Island", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            repeat(3) { builder = builder.withCardInLibrary(1, "Grizzly Bears") }
            val game = builder.build()

            game.castSpell(1, "Kaleidostone").error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Kaleidostone") shouldBe true
            game.isInHand(1, "Grizzly Bears") shouldBe true
        }

        test("{5}, tap, sacrifice: adds one mana of each color") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Kaleidostone")
                .withLandsOnBattlefield(1, "Wastes", 5)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val stone = game.findPermanent("Kaleidostone")!!
            val abilityId = cardRegistry.requireCard("Kaleidostone").script.activatedAbilities[0].id
            game.execute(ActivateAbility(game.player1Id, stone, abilityId)).error shouldBe null

            val pool = game.state.getEntity(game.player1Id)?.get<ManaPoolComponent>()
            for (color in listOf(Color.WHITE, Color.BLUE, Color.BLACK, Color.RED, Color.GREEN)) {
                pool?.getAmount(color) shouldBe 1
            }
            game.isOnBattlefield("Kaleidostone") shouldBe false
            game.isInGraveyard(1, "Kaleidostone") shouldBe true
        }
    }
}
