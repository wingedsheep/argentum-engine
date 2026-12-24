package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import io.kotest.matchers.shouldBe

class SanctuaryBladeScenarioTest : ScenarioTestBase() {
    init {
        test("choosing a color is required only when equip changes the host") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sanctuary Blade")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 6)
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Sanctuary Blade")!!,
                cardRegistry.getCard("Sanctuary Blade")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!))
            )).error shouldBe null
            game.resolveStack()

            val decision = game.state.pendingDecision as ChooseColorDecision
            game.submitDecision(ColorChosenResponse(decision.id, Color.RED)).error shouldBe null
            game.resolveStack()
            val bear = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bear) shouldBe 4
            game.state.projectedState.hasKeyword(bear, "PROTECTION_FROM_RED") shouldBe true
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Sanctuary Blade")!!,
                cardRegistry.getCard("Sanctuary Blade")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!))
            )).error shouldBe null
            game.resolveStack()

            game.state.pendingDecision shouldBe null
            game.state.projectedState.hasKeyword(bear, "PROTECTION_FROM_RED") shouldBe true
        }
    }
}
