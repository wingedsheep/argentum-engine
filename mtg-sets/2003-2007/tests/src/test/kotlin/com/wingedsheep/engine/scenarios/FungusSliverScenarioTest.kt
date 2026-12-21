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
 * Fungus Sliver — All Sliver creatures have "Whenever this creature is dealt damage, put a +1/+1
 * counter on it." (It must survive the damage to get the counter.)
 *
 * Might Sliver (+2/+2 to all Slivers) keeps the damaged Slivers alive.
 */
class FungusSliverScenarioTest : ScenarioTestBase() {

    private fun TestGame.plusCounters(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    init {
        test("every damaged Sliver creature gets a counter, whoever controls it, and non-Slivers don't") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Fungus Sliver")
                .withCardOnBattlefield(2, "Might Sliver")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Pyroclasm")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Pyroclasm").error shouldBe null
            game.resolveStack()

            game.plusCounters(game.findPermanent("Fungus Sliver")!!) shouldBe 1
            game.plusCounters(game.findPermanent("Might Sliver")!!) shouldBe 1
            game.plusCounters(game.findPermanent("Hill Giant")!!) shouldBe 0
        }

        test("two blockers damaging a Sliver at once give it one counter") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Fungus Sliver")
                .withCardOnBattlefield(1, "Might Sliver")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .withCardOnBattlefield(2, "Mons's Goblin Raiders")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Might Sliver" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(
                mapOf(
                    "Llanowar Elves" to listOf("Might Sliver"),
                    "Mons's Goblin Raiders" to listOf("Might Sliver")
                )
            ).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)

            game.plusCounters(game.findPermanent("Might Sliver")!!) shouldBe 1
        }

        test("two Fungus Slivers each grant the ability, so a damaged Sliver gets two counters") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Fungus Sliver")
                .withCardOnBattlefield(1, "Fungus Sliver")
                .withCardOnBattlefield(1, "Might Sliver")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val might = game.findPermanent("Might Sliver")!!
            game.castSpell(1, "Shock", might).error shouldBe null
            game.resolveStack()

            game.plusCounters(might) shouldBe 2
        }

        test("a Sliver that dies to the damage gets no counter and stays dead") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Fungus Sliver")
                .withCardOnBattlefield(2, "Metallic Sliver")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val metallic = game.findPermanent("Metallic Sliver")!!
            game.castSpell(1, "Shock", metallic).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Metallic Sliver") shouldBe true
            withClue("the trigger finds no creature to put the counter on") {
                game.plusCounters(metallic) shouldBe 0
            }
        }
        test("a Sliver dealt damage in the combat that kills Fungus Sliver still gets its counter") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Fungus Sliver")
                .withCardOnBattlefield(1, "Watcher Sliver")
                .withCardOnBattlefield(2, "Craw Wurm")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Fungus Sliver" to 2, "Watcher Sliver" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(
                mapOf("Craw Wurm" to listOf("Fungus Sliver"), "Llanowar Elves" to listOf("Watcher Sliver"))
            ).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)

            game.isInGraveyard(1, "Fungus Sliver") shouldBe true
            withClue("Fungus Sliver was on the battlefield, granting the ability, when the damage was dealt") {
                game.plusCounters(game.findPermanent("Watcher Sliver")!!) shouldBe 1
            }
        }
    }
}
