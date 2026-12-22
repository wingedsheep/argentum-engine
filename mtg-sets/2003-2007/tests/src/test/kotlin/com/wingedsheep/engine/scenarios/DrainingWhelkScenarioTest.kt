package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Draining Whelk (TSP #57, {4}{U}{U} Creature — Illusion 1/1).
 *
 *   Flash, flying.
 *   When this creature enters, counter target spell. Put X +1/+1 counters on this creature, where
 *   X is that spell's mana value.
 *
 * X is read *after* the counter, off a spell that has already left the stack, so the two tests pin
 * both sides of that read: an {X} spell keeps its announced X once it's in the graveyard (the
 * 2021-03-19 ruling — a read off the graveyard card would see X = 0), and a legal target that
 * can't be countered still pays out at its live mana value.
 */
class DrainingWhelkScenarioTest : ScenarioTestBase() {

    /** Bob is active and casts [spell] off [lands]; Alice holds the Whelk and six Islands. */
    private fun board(spell: String, land: String, lands: Int) = scenario()
        .withPlayers("Alice", "Bob")
        .withCardInHand(1, "Draining Whelk")
        .withLandsOnBattlefield(1, "Island", 6)
        .withCardInHand(2, spell)
        .withLandsOnBattlefield(2, land, lands)
        .apply {
            repeat(4) {
                withCardInLibrary(1, "Island")
                withCardInLibrary(2, land)
            }
        }
        .withActivePlayer(2)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.stackSpell(name: String): EntityId? =
        state.stack.find { state.getEntity(it)?.get<CardComponent>()?.name == name }

    /** Alice flashes the Whelk in over Bob's spell and aims its trigger at [target]. */
    private fun TestGame.flashWhelkAt(target: String) {
        passPriority()
        castSpell(1, "Draining Whelk").error shouldBe null
        resolveStack()
        if (hasPendingDecision()) {
            val spell = stackSpell(target) ?: error("$target is not on the stack")
            selectTargets(listOf(spell)).error shouldBe null
            resolveStack()
        }
    }

    private fun TestGame.whelkCounters(): Int =
        state.getEntity(findPermanent("Draining Whelk")!!)!!
            .get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    init {
        context("Draining Whelk") {

            test("an {X} spell is countered and its announced X counts toward the counters") {
                val game = board(spell = "Mind Spring", land = "Island", lands = 5)
                val bobHand = game.handSize(2)

                game.castXSpell(2, "Mind Spring", xValue = 3).error shouldBe null
                game.flashWhelkAt("Mind Spring")

                withClue("Mind Spring is countered and draws nothing") {
                    game.isInGraveyard(2, "Mind Spring") shouldBe true
                    game.handSize(2) shouldBe bobHand - 1
                }
                withClue("{X}{U}{U} with X = 3 is mana value 5, read off the countered spell") {
                    game.whelkCounters() shouldBe 5
                    val whelk = game.findPermanent("Draining Whelk")!!
                    game.state.projectedState.getPower(whelk) shouldBe 6
                    game.state.projectedState.getToughness(whelk) shouldBe 6
                }
            }

            test("a spell that can't be countered still gives the Whelk its counters") {
                val game = board(spell = "Kavu Chameleon", land = "Forest", lands = 5)

                game.castSpell(2, "Kavu Chameleon").error shouldBe null
                game.flashWhelkAt("Kavu Chameleon")

                withClue("the target was legal, so the Kavu resolves but the counters are still put") {
                    game.isOnBattlefield("Kavu Chameleon") shouldBe true
                    game.whelkCounters() shouldBe 5
                }
            }
        }
    }
}
