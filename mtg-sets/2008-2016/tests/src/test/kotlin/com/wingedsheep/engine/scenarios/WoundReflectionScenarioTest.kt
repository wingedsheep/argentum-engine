package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.shm.cards.WoundReflection
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Wound Reflection (SHM #81) — "At the beginning of each end step, each opponent loses life equal
 * to the life they lost this turn."
 *
 * Pins the per-opponent amount: in a three-player game each opponent loses exactly what *they*
 * lost this turn (not a total, not another opponent's), and the controller's own loss is ignored.
 */
class WoundReflectionScenarioTest : FunSpec({

    fun GameTestDriver.resolveStack() {
        var guard = 0
        while ((stackSize > 0 || isPaused) && guard++ < 40) {
            if (isPaused) autoResolveDecision() else passPriority(state.priorityPlayerId!!)
        }
    }

    fun GameTestDriver.bolt(caster: EntityId, victim: EntityId) {
        giveMana(caster, Color.RED, 1)
        castSpellWithTargets(caster, putCardInHand(caster, "Lightning Bolt"), listOf(ChosenTarget.Player(victim)))
            .error shouldBe null
        resolveStack()
    }

    test("each opponent loses the life they themselves lost this turn") {
        val d = GameTestDriver().apply { registerCards(TestCards.all + WoundReflection) }
        val players = d.initMultiplayer(List(3) { Deck.of("Swamp" to 40) }, startingPlayer = 0)
        val (you, oppA, oppB) = players
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.putPermanentOnBattlefield(you, "Wound Reflection")

        d.bolt(you, oppA)
        d.bolt(you, oppB)
        d.bolt(you, oppB)
        d.bolt(you, you)

        d.getLifeTotal(oppA) shouldBe 17
        d.getLifeTotal(oppB) shouldBe 14

        d.passPriorityUntil(Step.END)
        d.resolveStack()

        withClue("opponent A lost 3 this turn, so loses 3 more") { d.getLifeTotal(oppA) shouldBe 14 }
        withClue("opponent B lost 6 this turn, so loses 6 more") { d.getLifeTotal(oppB) shouldBe 8 }
        withClue("the controller is not an opponent") { d.getLifeTotal(you) shouldBe 17 }
    }
})
