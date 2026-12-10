package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Stinkdrinker Bandit (MOR #80, {3}{B}, 2/1 Goblin Rogue).
 *
 *   Prowl {1}{B}
 *   Whenever a Rogue you control attacks and isn't blocked, it gets +2/+1 until end of turn.
 *
 * The trigger fires once per unblocked Rogue you control (the Bandit included), pumping that Rogue;
 * blocked Rogues and unblocked non-Rogues get nothing.
 */
class StinkdrinkerBanditScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Stinkdrinker Bandit")
        .withCardOnBattlefield(1, "Prickly Boggart")
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withCardOnBattlefield(2, "Hill Giant")
        .withCardInLibrary(1, "Swamp")
        .withCardInLibrary(2, "Swamp")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun ScenarioTestBase.TestGame.attackWithAll() {
        passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        declareAttackers(
            mapOf("Stinkdrinker Bandit" to 2, "Prickly Boggart" to 2, "Grizzly Bears" to 2)
        ).error shouldBe null
        passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
    }

    private fun ScenarioTestBase.TestGame.stats(name: String): Pair<Int?, Int?> {
        val id = findPermanent(name)!!
        return state.projectedState.getPower(id) to state.projectedState.getToughness(id)
    }

    init {
        test("each unblocked Rogue you control gets +2/+1; an unblocked non-Rogue does not") {
            val game = board()
            game.attackWithAll()
            game.declareBlockers(mapOf("Hill Giant" to listOf("Grizzly Bears"))).error shouldBe null
            game.resolveStack()

            game.stats("Stinkdrinker Bandit") shouldBe (4 to 2)
            game.stats("Prickly Boggart") shouldBe (3 to 2)
            game.stats("Grizzly Bears") shouldBe (2 to 2)
        }

        test("a blocked Rogue gets nothing while the unblocked one is pumped") {
            val game = board()
            game.attackWithAll()
            game.declareBlockers(mapOf("Hill Giant" to listOf("Stinkdrinker Bandit"))).error shouldBe null
            game.resolveStack()

            game.stats("Stinkdrinker Bandit") shouldBe (2 to 1)
            game.stats("Prickly Boggart") shouldBe (3 to 2)
        }

        test("a changeling is a Rogue: its unblocked attack is pumped too") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Stinkdrinker Bandit")
                .withCardOnBattlefield(1, "War-Spike Changeling")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("War-Spike Changeling" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.resolveStack()

            game.stats("War-Spike Changeling") shouldBe (5 to 4)
        }

        test("the bonus lasts until end of turn") {
            val game = board()
            game.attackWithAll()
            game.declareNoBlockers().error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 20
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            // 4 (Bandit) + 3 (Boggart) + 2 (Bears)
            game.getLifeTotal(2) shouldBe 11
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.stats("Stinkdrinker Bandit") shouldBe (2 to 1)
        }
    }
}
