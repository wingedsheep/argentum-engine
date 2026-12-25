package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class OkoyeMightyAndAdoredScenarioTest : ScenarioTestBase() {
    init {
        fun base() = scenario().withPlayers()
            .withCardOnBattlefield(1, "Okoye, Mighty and Adored")
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withCardInHand(1, "Jared Carthalion, True Heir")
            .withLandsOnBattlefield(1, "Mountain", 1)
            .withLandsOnBattlefield(1, "Forest", 1)
            .withLandsOnBattlefield(1, "Plains", 1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

        test("the watched attacker still triggers after losing all abilities") {
            val game = base()
                .withCardInHand(1, "Turn to Frog")
                .withLandsOnBattlefield(1, "Island", 2)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val okoye = game.findPermanent("Okoye, Mighty and Adored")!!
            game.castSpell(1, "Jared Carthalion, True Heir").error shouldBe null
            game.resolveStack()
            if (game.hasPendingDecision()) {
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
                game.resolveStack()
            }
            game.state.monarch shouldBe game.player2Id

            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.selectTargets(listOf(bears)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 3
            game.castSpell(1, "Turn to Frog", bears).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasLostAllAbilities(bears) shouldBe true

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2, "Okoye, Mighty and Adored" to 2)).error shouldBe null
            game.state.stack.size shouldBe 1
            game.resolveStack()
            game.state.projectedState.hasKeyword(bears, Keyword.DOUBLE_STRIKE) shouldBe true
            game.state.projectedState.hasKeyword(bears, Keyword.TRAMPLE) shouldBe true
            game.state.projectedState.hasKeyword(okoye, Keyword.DOUBLE_STRIKE) shouldBe false
        }

        test("attacking a player who is not the monarch does not trigger") {
            val game = base().build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.selectTargets(listOf(bears)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 3
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.state.stack.size shouldBe 0
            game.state.projectedState.hasKeyword(bears, Keyword.DOUBLE_STRIKE) shouldBe false
        }
    }
}
