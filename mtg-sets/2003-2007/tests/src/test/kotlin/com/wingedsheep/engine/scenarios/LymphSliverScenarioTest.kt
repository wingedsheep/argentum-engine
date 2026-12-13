package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Scenario tests for Lymph Sliver (FUT #26) — {4}{W} Creature — Sliver 3/3.
 *
 * "All Sliver creatures have absorb 1."
 */
class LymphSliverScenarioTest : ScenarioTestBase() {

    private fun TestGame.damageOn(name: String): Int =
        state.getEntity(findPermanent(name)!!)?.get<DamageComponent>()?.amount ?: 0

    private fun board() = scenario().withPlayers("Player", "Opponent")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    init {
        test("every Sliver creature has absorb 1, the opponent's and Lymph Sliver itself included") {
            val game = board()
                .withCardOnBattlefield(1, "Lymph Sliver")
                .withCardOnBattlefield(2, "Muscle Sliver")
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            fun has(name: String) = game.state.projectedState.hasKeyword(game.findPermanent(name)!!, Keyword.ABSORB)
            has("Lymph Sliver") shouldBe true
            has("Muscle Sliver") shouldBe true
            has("Hill Giant") shouldBe false
            withClue("the client shows the granted keyword by its name") {
                val shown = game.getClientState(2).cards[game.findPermanent("Muscle Sliver")!!]!!
                (Keyword.ABSORB in shown.keywords) shouldBe true
            }
        }

        test("a Lightning Bolt leaves a lone 3/3 Lymph Sliver alive") {
            val game = board()
                .withCardOnBattlefield(2, "Lymph Sliver")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Lymph Sliver")!!).error shouldBe null
            game.resolveStack()
            game.hasPendingDecision() shouldBe false
            game.damageOn("Lymph Sliver") shouldBe 2
        }

        test("two Lymph Slivers are cumulative and ask nothing") {
            val game = board()
                .withCardOnBattlefield(2, "Lymph Sliver")
                .withCardOnBattlefield(2, "Lymph Sliver")
                .withCardOnBattlefield(2, "Metallic Sliver")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            game.castSpell(1, "Shock", game.findPermanent("Metallic Sliver")!!).error shouldBe null
            game.resolveStack()
            game.hasPendingDecision() shouldBe false
            game.isOnBattlefield("Metallic Sliver") shouldBe true
            game.damageOn("Metallic Sliver") shouldBe 0
        }

        test("in combat it survives blocking a creature its own size") {
            val game = board()
                .withCardOnBattlefield(1, "Hill Giant", summoningSickness = false)
                .withCardOnBattlefield(2, "Lymph Sliver", summoningSickness = false)
                .build()
            val sliver = game.findPermanent("Lymph Sliver")!!
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Lymph Sliver" to listOf("Hill Giant"))).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            withClue("the 3/3 blocker survives a 3-power attacker and kills it") {
                game.state.getBattlefield().contains(sliver) shouldBe true
                game.damageOn("Lymph Sliver") shouldBe 2
                game.isOnBattlefield("Hill Giant") shouldBe false
            }
        }
    }
}
