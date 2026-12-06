package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Distortion Strike (ROE #60) — {U} Sorcery.
 *
 * "Target creature gets +1/+0 until end of turn and can't be blocked this turn. Rebound"
 *
 * Ruling (2010-06-15): it doesn't grant an ability — it changes the game rules, so the creature
 * can't be blocked even if it loses all abilities (Turn to Frog afterwards).
 */
class DistortionStrikeScenarioTest : ScenarioTestBase() {

    init {
        fun board() = scenario()
            .withPlayers("Alice", "Bob")
            .withCardInHand(1, "Distortion Strike")
            .withCardInHand(1, "Turn to Frog")
            .withLandsOnBattlefield(1, "Island", 3)
            .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
            .withCardOnBattlefield(2, "Hill Giant")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun ScenarioTestBase.TestGame.cast(name: String, target: String) {
            castSpell(1, name, findPermanent(target)!!).error shouldBe null
            if (getPendingDecision() is SelectManaSourcesDecision) submitManaSourcesAutoPay()
            resolveStack()
        }

        test("the target gets +1/+0, can't be blocked, and the spell rebounds into exile") {
            val game = board()
            game.cast("Distortion Strike", "Grizzly Bears")

            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bears) shouldBe 3
            game.state.projectedState.hasKeyword(bears, AbilityFlag.CANT_BE_BLOCKED) shouldBe true
            withClue("cast from hand, rebound exiles it") {
                game.isInExile(1, "Distortion Strike") shouldBe true
                game.state.delayedTriggers.size shouldBe 1
            }

            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            withClue("Hill Giant can't block the Bears") {
                game.declareBlockers(mapOf("Hill Giant" to listOf("Grizzly Bears"))).error shouldNotBe null
            }
        }

        test("the creature stays unblockable after it loses all abilities") {
            val game = board()
            game.cast("Distortion Strike", "Grizzly Bears")
            game.cast("Turn to Frog", "Grizzly Bears")

            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.hasKeyword(bears, AbilityFlag.CANT_BE_BLOCKED) shouldBe true

            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Hill Giant" to listOf("Grizzly Bears"))).error shouldNotBe null
        }
    }
}
