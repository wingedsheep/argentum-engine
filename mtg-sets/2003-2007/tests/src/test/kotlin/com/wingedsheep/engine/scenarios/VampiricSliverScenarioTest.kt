package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Vampiric Sliver — All Sliver creatures have "Whenever a creature dealt damage by this creature
 * this turn dies, put a +1/+1 counter on this creature."
 *
 * Watcher Sliver (+0/+2 to all Slivers) keeps the damaging Slivers alive through combat.
 */
class VampiricSliverScenarioTest : ScenarioTestBase() {

    private fun TestGame.plusCounters(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    init {
        test("a Sliver that kills a blocker gets a counter, and a non-Sliver doesn't") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Vampiric Sliver")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Vampiric Sliver" to 2, "Hill Giant" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(
                mapOf("Grizzly Bears" to listOf("Vampiric Sliver"), "Llanowar Elves" to listOf("Hill Giant"))
            ).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)

            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Llanowar Elves") shouldBe true
            game.plusCounters(game.findPermanent("Vampiric Sliver")!!) shouldBe 1
            game.plusCounters(game.findPermanent("Hill Giant")!!) shouldBe 0
        }

        test("two Vampiric Slivers each grant the ability, so a Sliver's kill gives it two counters") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Vampiric Sliver")
                .withCardOnBattlefield(1, "Vampiric Sliver")
                .withCardOnBattlefield(1, "Watcher Sliver")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Watcher Sliver" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Watcher Sliver"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)

            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.plusCounters(game.findPermanent("Watcher Sliver")!!) shouldBe 2
        }

        test("a Vampiric Sliver dying alongside another Sliver's victim still grants that Sliver the counter") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Vampiric Sliver")
                .withCardOnBattlefield(1, "Watcher Sliver")
                .withCardOnBattlefield(2, "Craw Wurm")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Vampiric Sliver" to 2, "Watcher Sliver" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(
                mapOf("Craw Wurm" to listOf("Vampiric Sliver"), "Grizzly Bears" to listOf("Watcher Sliver"))
            ).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)

            game.isInGraveyard(1, "Vampiric Sliver") shouldBe true
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            withClue("the dies trigger looks back to when Vampiric Sliver was still granting it (2006-09-25 ruling)") {
                game.plusCounters(game.findPermanent("Watcher Sliver")!!) shouldBe 1
            }
        }
    }
}
