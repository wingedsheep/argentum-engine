package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.arb.cards.RetaliatorGriffin
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Retaliator Griffin (Alara Reborn #123) — "Whenever a source an opponent controls deals damage to
 * you, you may put that many +1/+1 counters on this creature."
 *
 * Any source counts (here a burn spell, not a creature); the count is the damage dealt; the counters
 * are optional; and the Griffin's controller's own sources don't trigger it.
 */
class RetaliatorGriffinScenarioTest : ScenarioTestBase() {

    private val burn = card("Burn Test") {
        manaCost = "{0}"
        typeLine = "Instant"
        oracleText = "Burn Test deals 3 damage to target player."
        spell {
            val t = target(Targets.Player)
            effect = Effects.DealDamage(3, t)
        }
    }

    private fun board(activePlayer: Int) = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Retaliator Griffin", summoningSickness = false)
        .withCardInHand(1, "Burn Test")
        .withCardInHand(2, "Burn Test")
        .withCardInLibrary(1, "Plains")
        .withCardInLibrary(2, "Mountain")
        .withActivePlayer(activePlayer)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.plusOnes(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    init {
        cardRegistry.register(RetaliatorGriffin)
        cardRegistry.register(burn)

        context("Retaliator Griffin") {

            test("an opponent's burn spell to you puts that many +1/+1 counters on it") {
                val game = board(activePlayer = 2)
                val griffin = game.findPermanent("Retaliator Griffin")!!

                game.castSpellTargetingPlayer(2, "Burn Test", 1).error shouldBe null
                game.resolveStack()
                game.getPendingDecision() shouldNotBe null
                game.answerYesNo(true)
                game.resolveStack()

                game.getLifeTotal(1) shouldBe 17
                game.plusOnes(griffin) shouldBe 3
            }

            test("the counters are optional") {
                val game = board(activePlayer = 2)
                val griffin = game.findPermanent("Retaliator Griffin")!!

                game.castSpellTargetingPlayer(2, "Burn Test", 1).error shouldBe null
                game.resolveStack()
                game.answerYesNo(false)
                game.resolveStack()

                game.getLifeTotal(1) shouldBe 17
                game.plusOnes(griffin) shouldBe 0
            }

            test("damage from a source you control does not trigger it") {
                val game = board(activePlayer = 1)
                val griffin = game.findPermanent("Retaliator Griffin")!!

                game.castSpellTargetingPlayer(1, "Burn Test", 1).error shouldBe null
                game.resolveStack()

                game.getPendingDecision() shouldBe null
                game.getLifeTotal(1) shouldBe 17
                game.plusOnes(griffin) shouldBe 0
            }
        }
    }
}
