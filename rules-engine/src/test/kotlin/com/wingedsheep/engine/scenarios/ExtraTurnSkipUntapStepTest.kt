package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.player.ExtraTurnsComponent
import com.wingedsheep.engine.state.components.player.SkipNextUntapStepComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.SkipExtraTurns
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * `TakeExtraTurn(skipUntapStep = true)` — "Take an extra turn after this one. Skip the untap step
 * of that turn." (Savor the Moment).
 *
 * The skip is bound to the extra turn this effect creates: it applies to that turn's untap step
 * only (the taker's following turn untaps normally), it never applies if the extra turn is itself
 * skipped as it would begin (CR 614.10 — the rider rides on the pending turn), it skips the
 * untap step for the whole step (phasing too, CR 500.11), and because it is not a "skip your next
 * untap step" effect it doesn't use up one that is pending (CR 614.10a): that one waits for the
 * next untap step that isn't skipped.
 */
class ExtraTurnSkipUntapStepTest : FunSpec({

    val skipExtraTurns = card("Skip Extra Turns (Each)") {
        typeLine = "Artifact"
        replacementEffect(SkipExtraTurns())
    }

    fun driver(): Pair<GameTestDriver, List<EntityId>> {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + skipExtraTurns)
        val ids = d.initMultiplayer(List(2) { Deck.of("Plains" to 40) })
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.activePlayer shouldBe ids[0]
        return d to ids
    }

    fun GameTestDriver.takeExtraTurn(taker: EntityId, skipUntapStep: Boolean) {
        val result = services.effectExecutorRegistry.execute(state,
            Effects.TakeExtraTurn(EffectTarget.Controller, skipUntapStep = skipUntapStep),
            EffectContext(sourceId = null, controllerId = taker))
        result.error shouldBe null
        replaceState(result.state)
    }

    fun GameTestDriver.endTurn() {
        val result = services.turnManager.endTurn(state)
        result.error shouldBe null
        replaceState(result.state)
    }

    fun GameTestDriver.tapped(id: EntityId) = state.getEntity(id)!!.has<TappedComponent>()

    test("the extra turn's untap step is skipped; the taker's next turn untaps normally") {
        val (d, p) = driver()
        val land = d.putPermanentOnBattlefield(p[0], "Plains").also(d::tapPermanent)
        d.takeExtraTurn(p[0], skipUntapStep = true)
        d.state.getEntity(p[0])!!.get<ExtraTurnsComponent>()!!.pending.single().skipUntapStep shouldBe true

        d.endTurn()
        withClue("the extra turn began, and its untap step left the land tapped") {
            d.activePlayer shouldBe p[0]
            d.state.isExtraTurn shouldBe true
            d.state.untapStepSkippedThisTurn shouldBe true
            d.tapped(land) shouldBe true
        }

        d.endTurn()
        withClue("the opponent's turn clears the rider") {
            d.activePlayer shouldBe p[1]
            d.state.untapStepSkippedThisTurn shouldBe false
        }
        d.endTurn()
        withClue("the taker's next regular turn untaps as usual") {
            d.activePlayer shouldBe p[0]
            d.tapped(land) shouldBe false
        }
    }

    test("control: an extra turn without the rider untaps") {
        val (d, p) = driver()
        val land = d.putPermanentOnBattlefield(p[0], "Plains").also(d::tapPermanent)
        d.takeExtraTurn(p[0], skipUntapStep = false)
        d.endTurn()
        d.activePlayer shouldBe p[0]
        d.state.untapStepSkippedThisTurn shouldBe false
        d.tapped(land) shouldBe false
    }

    test("the skip applies to the extra turn's active player only, not to the opponent's next turn") {
        val (d, p) = driver()
        val theirs = d.putPermanentOnBattlefield(p[1], "Plains").also(d::tapPermanent)
        d.takeExtraTurn(p[0], skipUntapStep = true)
        d.endTurn() // extra turn
        d.tapped(theirs) shouldBe true // not their untap step anyway
        d.endTurn() // opponent's turn
        d.activePlayer shouldBe p[1]
        d.tapped(theirs) shouldBe false
    }

    test("an extra turn skipped as it would begin takes the rider with it") {
        val (d, p) = driver()
        d.putPermanentOnBattlefield(p[1], skipExtraTurns.name)
        val theirs = d.putPermanentOnBattlefield(p[1], "Plains").also(d::tapPermanent)
        d.takeExtraTurn(p[0], skipUntapStep = true)
        d.endTurn()
        withClue("the extra turn is skipped, so the opponent's turn is next and untaps normally") {
            d.activePlayer shouldBe p[1]
            d.state.untapStepSkippedThisTurn shouldBe false
            d.tapped(theirs) shouldBe false
        }
    }

    test("a pending 'skip your next untap step' is not used up by the extra turn's skip") {
        val (d, p) = driver()
        val land = d.putPermanentOnBattlefield(p[0], "Plains").also(d::tapPermanent)
        d.replaceState(d.state.updateEntity(p[0]) { it.with(SkipNextUntapStepComponent()) })
        d.takeExtraTurn(p[0], skipUntapStep = true)
        d.endTurn()

        // Two skip effects apply to the same untap step: the affected player picks which one is
        // applied (CR 616.1). Keeping the pending skip is the last option.
        val choice = d.pendingDecision as ChooseOptionDecision
        d.submitDecision(p[0], OptionChosenResponse(choice.id, choice.options.lastIndex)).error shouldBe null
        withClue("the extra turn's untap step was skipped and the pending skip still waits") {
            d.activePlayer shouldBe p[0]
            d.tapped(land) shouldBe true
            d.state.getEntity(p[0])!!.has<SkipNextUntapStepComponent>() shouldBe true
        }

        d.endTurn() // opponent
        d.endTurn() // taker's next regular turn: the pending skip is spent here
        withClue("the pending skip applies to the next untap step that isn't otherwise skipped") {
            d.activePlayer shouldBe p[0]
            d.tapped(land) shouldBe true
            d.state.getEntity(p[0])!!.has<SkipNextUntapStepComponent>() shouldBe false
        }
    }
})
