package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.combat.GoadedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class KaimaTheFracturedCalmScenarioTest : ScenarioTestBase() {

    init {
        test("only newly goaded opponents' creatures enchanted by your Auras count") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Kaima, the Fractured Calm")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Walking Corpse")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardAttachedTo(1, "Pacifism", "Grizzly Bears")
                .withCardAttachedTo(1, "Holy Strength", "Grizzly Bears")
                .withCardAttachedTo(1, "Unholy Strength", "Walking Corpse")
                .withCardAttachedTo(2, "Rancor", "Hill Giant")
                .inPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                .build()
            val kaima = game.findPermanent("Kaima, the Fractured Calm")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val corpse = game.findPermanent("Walking Corpse")!!
            val giant = game.findPermanent("Hill Giant")!!
            game.state = game.state.updateEntity(corpse) { it.with(GoadedComponent(setOf(game.player1Id))) }

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()

            game.state.getEntity(bears)?.get<GoadedComponent>()?.goaderIds shouldBe setOf(game.player1Id)
            game.state.getEntity(corpse)?.get<GoadedComponent>()?.goaderIds shouldBe setOf(game.player1Id)
            game.state.getEntity(giant)?.get<GoadedComponent>() shouldBe null
            game.state.projectedState.getPower(kaima) shouldBe 4
        }

        test("another player's goad does not prevent Kaima's goad") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Kaima, the Fractured Calm")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardAttachedTo(1, "Pacifism", "Grizzly Bears")
                .inPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state = game.state.updateEntity(bears) { it.with(GoadedComponent(setOf(game.player2Id))) }
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()

            game.state.getEntity(bears)?.get<GoadedComponent>()?.goaderIds shouldBe
                setOf(game.player1Id, game.player2Id)
            game.state.projectedState.getPower(game.findPermanent("Kaima, the Fractured Calm")!!) shouldBe 4
        }
    }
}
