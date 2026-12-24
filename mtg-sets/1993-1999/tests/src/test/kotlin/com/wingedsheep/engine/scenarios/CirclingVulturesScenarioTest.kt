package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class CirclingVulturesScenarioTest : ScenarioTestBase() {
    init {
        test("discarding is a special action with no stack object and requires the printed permission") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Circling Vultures")
                .withCardInHand(1, "Swamp")
                .build()
            val vultures = game.findCardsInHand(1, "Circling Vultures").single()
            val action = game.getLegalActions(1).map { it.action }.filterIsInstance<ActivateAbility>()
                .single { it.sourceId == vultures }
            val swamp = game.findCardsInHand(1, "Swamp").single()
            (game.execute(action.copy(sourceId = swamp)).error != null) shouldBe true
            game.execute(action).error shouldBe null
            game.state.stack.size shouldBe 0
            game.state.priorityPlayerId shouldBe game.player1Id
            game.isInGraveyard(1, "Circling Vultures") shouldBe true
            game.isInHand(1, "Swamp") shouldBe true
            (game.execute(action).error != null) shouldBe true
        }

        test("the discard remains available under a nonmana activation lock") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Circling Vultures")
                .withCardInHand(1, "Abeyance")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardInLibrary(1, "Island")
                .build()
            game.castSpellTargetingPlayer(1, "Abeyance", 1).error shouldBe null
            game.resolveStack()
            val vultures = game.findCardsInHand(1, "Circling Vultures").single()
            val action = game.getLegalActions(1).map { it.action }.filterIsInstance<ActivateAbility>()
                .single { it.sourceId == vultures }
            game.execute(action).error shouldBe null
            game.isInGraveyard(1, "Circling Vultures") shouldBe true
            game.state.stack.size shouldBe 0
        }

        test("a spell with split second does not prohibit the discard special action") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Circling Vultures")
                .withCardInHand(1, "Sudden Shock")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .build()
            game.castSpellTargetingPlayer(1, "Sudden Shock", 2).error shouldBe null
            val vultures = game.findCardsInHand(1, "Circling Vultures").single()
            val action = game.getLegalActions(1).map { it.action }.filterIsInstance<ActivateAbility>()
                .single { it.sourceId == vultures }
            game.execute(action).error shouldBe null
            game.isInGraveyard(1, "Circling Vultures") shouldBe true
            game.state.stack.size shouldBe 1
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 18
        }
    }
}
