package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.arb.cards.SigilCaptain
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.matchers.shouldBe

/**
 * Sigil Captain (Alara Reborn #77) — "Whenever a creature you control enters, if that creature is
 * 1/1, put two +1/+1 counters on it."
 *
 * A 1/1 gets the counters; a 2/2 doesn't trigger it at all; and the intervening "if" is checked again
 * on resolution, so a 1/1 that is no longer 1/1 by then gets nothing.
 */
class SigilCaptainScenarioTest : ScenarioTestBase() {

    private val soldier = card("Sigil Test Soldier") {
        manaCost = "{0}"
        typeLine = "Creature — Human Soldier"
        power = 1
        toughness = 1
    }

    private val bear = card("Sigil Test Bear") {
        manaCost = "{0}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
    }

    private val growth = card("Sigil Test Growth") {
        manaCost = "{0}"
        typeLine = "Instant"
        oracleText = "Put a +1/+1 counter on target creature."
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
        }
    }

    private fun board(creature: String) = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Sigil Captain", summoningSickness = false)
        .withCardInHand(1, creature)
        .withCardInHand(1, "Sigil Test Growth")
        .withCardInLibrary(1, "Plains")
        .withCardInLibrary(2, "Plains")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.plusOnes(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    init {
        cardRegistry.register(SigilCaptain)
        cardRegistry.register(soldier)
        cardRegistry.register(bear)
        cardRegistry.register(growth)

        context("Sigil Captain") {

            test("a 1/1 creature entering gets two +1/+1 counters") {
                val game = board("Sigil Test Soldier")

                game.castSpell(1, "Sigil Test Soldier").error shouldBe null
                game.resolveStack()

                val soldierId = game.findPermanent("Sigil Test Soldier")!!
                game.plusOnes(soldierId) shouldBe 2
            }

            test("a 2/2 creature entering does not trigger it") {
                val game = board("Sigil Test Bear")

                game.castSpell(1, "Sigil Test Bear").error shouldBe null
                game.passPriority()
                game.passPriority()

                val bearId = game.findPermanent("Sigil Test Bear")!!
                game.state.stack.size shouldBe 0
                game.plusOnes(bearId) shouldBe 0
            }

            test("does nothing if the creature is no longer 1/1 when the trigger resolves") {
                val game = board("Sigil Test Soldier")

                game.castSpell(1, "Sigil Test Soldier").error shouldBe null
                game.passPriority()
                game.passPriority()

                // The creature spell resolved and the Captain's trigger is waiting on the stack.
                val soldierId = game.findPermanent("Sigil Test Soldier")!!
                game.state.stack.size shouldBe 1

                // In response, make it a 2/2.
                game.castSpell(1, "Sigil Test Growth", soldierId).error shouldBe null
                game.resolveStack()

                game.state.stack.size shouldBe 0
                game.plusOnes(soldierId) shouldBe 1
            }
        }
    }
}
