package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.mechanics.combat.DirectedAttackRequirements
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TheBrothersWarScenarioTest : ScenarioTestBase() {
    init {
        test("chapter one makes two tapped Powerstones") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "The Brothers' War")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "The Brothers' War").error shouldBe null
            game.resolveStack()
            val stones = game.findPermanents("Powerstone")
            stones.size shouldBe 2
            stones.all { game.state.getEntity(it)!!.has<TappedComponent>() } shouldBe true
        }

        test("chapter two directs attacks both ways and includes creatures cast afterward") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "The Brothers' War")
                .withCardInHand(1, "Raging Goblin")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "The Brothers' War").error shouldBe null
            game.resolveStack()
            repeat(2) {
                game.passUntilPhase(Phase.ENDING, Step.END)
                game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            }
            if (game.hasPendingDecision()) {
                game.selectTargets(listOf(game.player1Id, game.player2Id)).error shouldBe null
            }
            game.resolveStack()
            game.castSpell(1, "Raging Goblin").error shouldBe null
            game.resolveStack()
            val attacks = DirectedAttackRequirements(game.state, cardRegistry, services.predicateEvaluator)
            attacks.namedDefendersOf(game.findPermanent("Raging Goblin")!!) shouldBe setOf(game.player2Id)
            attacks.namedDefendersOf(game.findPermanent("Grizzly Bears")!!) shouldBe setOf(game.player1Id)
        }
    }
}
