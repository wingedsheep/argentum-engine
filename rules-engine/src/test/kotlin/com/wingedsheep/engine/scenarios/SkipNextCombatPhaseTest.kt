package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.StepChangedEvent
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.components.player.AdditionalPhasesComponent
import com.wingedsheep.engine.state.components.player.CombatPhaseEndedThisTurnComponent
import com.wingedsheep.engine.state.components.player.ExtraPhaseKind
import com.wingedsheep.engine.state.components.player.QueuedPhase
import com.wingedsheep.engine.state.components.player.SkipCombatPhasesComponent
import com.wingedsheep.engine.state.components.player.SkipNextCombatPhaseComponent
import com.wingedsheep.engine.state.components.player.SkippedTurnPartsComponent
import com.wingedsheep.engine.state.components.player.SkippingCombatPhaseComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.SkipDuration
import com.wingedsheep.sdk.scripting.effects.SkipStepOrPhaseEffect
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * "Skips their next combat phase" (Stonehorn Dignitary) — `SkipStepOrPhaseEffect(COMBAT_PHASE,
 * SkipDuration.NEXT)`, held as a counted [SkipNextCombatPhaseComponent].
 *
 * The turn flow is read off the [StepChangedEvent]s the active player's turn emits: that event is
 * what "at the beginning of combat" triggers key on, so a combat step missing from the list is one
 * that was proceeded past as though it didn't exist (CR 500.11), not merely one where nothing
 * happened. The pins:
 *  - one combat phase, natural or inserted, uses up one pending skip — never every combat of a turn;
 *  - two pending skips skip the next two, and a combat phase another effect already skips doesn't
 *    use one up (CR 614.10a);
 *  - only the active player's own combat phase counts.
 */
class SkipNextCombatPhaseTest : FunSpec({

    val combatSteps = listOf(
        Step.BEGIN_COMBAT, Step.DECLARE_ATTACKERS, Step.DECLARE_BLOCKERS, Step.COMBAT_DAMAGE, Step.END_COMBAT
    )

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun GameTestDriver.give(player: EntityId, update: (ComponentContainer) -> ComponentContainer) {
        replaceState(state.updateEntity(player, update))
    }

    /** Pass through the rest of the active player's turn, returning the steps it entered. */
    fun GameTestDriver.recordStepsThroughTurn(maxRounds: Int = 400): List<Step> {
        val startPlayer = activePlayer
        val firstEventIndex = events.size
        var guard = 0
        while (activePlayer == startPlayer && guard < maxRounds) {
            if (state.pendingDecision != null) autoResolveDecision() else bothPass()
            guard++
        }
        return events.drop(firstEventIndex).filterIsInstance<StepChangedEvent>().map { it.newStep }
    }

    fun GameTestDriver.pending(player: EntityId): Int =
        state.getEntity(player)?.get<SkipNextCombatPhaseComponent>()?.phases ?: 0

    test("the effect is constructible for the combat phase; the main phase still has no next-instance skip") {
        SkipStepOrPhaseEffect(TurnPart.COMBAT_PHASE, SkipDuration.NEXT).part shouldBe TurnPart.COMBAT_PHASE
        shouldThrow<IllegalArgumentException> { SkipStepOrPhaseEffect(TurnPart.MAIN_PHASE, SkipDuration.NEXT) }
    }

    test("a pending skip proceeds past every step of the natural combat phase and is used up") {
        val driver = createDriver()
        val active = driver.activePlayer!!
        driver.give(active) { it.with(SkipNextCombatPhaseComponent()) }

        var endedCombat = false
        val steps = buildList {
            val firstEventIndex = driver.events.size
            while (driver.activePlayer == active) {
                if (driver.currentStep == Step.POSTCOMBAT_MAIN) {
                    endedCombat = driver.state.getEntity(active)?.has<CombatPhaseEndedThisTurnComponent>() == true
                    withClue("the transient in-progress marker is gone once the phase is over") {
                        driver.state.getEntity(active)?.has<SkippingCombatPhaseComponent>() shouldBe false
                    }
                }
                if (driver.state.pendingDecision != null) driver.autoResolveDecision() else driver.bothPass()
            }
            addAll(driver.events.drop(firstEventIndex).filterIsInstance<StepChangedEvent>().map { it.newStep })
        }

        withClue("no combat step is entered — no priority and no beginning-of-combat trigger. Walked: $steps") {
            combatSteps.forEach { steps shouldNotContain it }
        }
        steps shouldContain Step.POSTCOMBAT_MAIN
        withClue("a skipped combat phase is not one that ran") { endedCombat shouldBe false }
        driver.pending(active) shouldBe 0

        withClue("one combat phase only: the player's next turn has its combat") {
            driver.passPriorityUntil(Step.PRECOMBAT_MAIN, active)
            driver.recordStepsThroughTurn() shouldContain Step.BEGIN_COMBAT
        }
    }

    test("a pending skip on the non-active player waits for their own combat phase") {
        val driver = createDriver()
        val active = driver.activePlayer!!
        val other = driver.getOpponent(active)
        driver.give(other) { it.with(SkipNextCombatPhaseComponent()) }

        driver.recordStepsThroughTurn() shouldContain Step.BEGIN_COMBAT
        driver.pending(other) shouldBe 1

        driver.passPriorityUntil(Step.PRECOMBAT_MAIN, other)
        driver.recordStepsThroughTurn() shouldNotContain Step.BEGIN_COMBAT
        driver.pending(other) shouldBe 0
    }

    test("an additional combat phase that comes first uses up the skip; the natural combat still happens") {
        val driver = createDriver()
        val active = driver.activePlayer!!
        driver.give(active) {
            it.with(SkipNextCombatPhaseComponent())
                .with(AdditionalPhasesComponent(listOf(QueuedPhase(ExtraPhaseKind.COMBAT))))
        }

        val steps = driver.recordStepsThroughTurn()
        withClue("exactly one combat phase happens — the natural one. Walked: $steps") {
            steps.count { it == Step.BEGIN_COMBAT } shouldBe 1
        }
        driver.pending(active) shouldBe 0
    }

    test("two pending skips skip the next two combat phases (CR 614.10a)") {
        val driver = createDriver()
        val active = driver.activePlayer!!
        driver.give(active) {
            it.with(SkipNextCombatPhaseComponent(phases = 2))
                .with(AdditionalPhasesComponent(listOf(QueuedPhase(ExtraPhaseKind.COMBAT))))
        }

        val steps = driver.recordStepsThroughTurn()
        withClue("the inserted and the natural combat phase are both skipped. Walked: $steps") {
            steps shouldNotContain Step.BEGIN_COMBAT
        }
        driver.pending(active) shouldBe 0
    }

    test("a combat phase already skipped this turn (Fatespinner) doesn't use up the pending skip") {
        val driver = createDriver()
        val active = driver.activePlayer!!
        driver.give(active) { it.with(SkipNextCombatPhaseComponent()).with(SkippedTurnPartsComponent(setOf(TurnPart.COMBAT_PHASE))) }

        driver.recordStepsThroughTurn() shouldNotContain Step.BEGIN_COMBAT
        withClue("the skip waits for the first combat phase that isn't otherwise skipped") {
            driver.pending(active) shouldBe 1
        }
    }

    test("a combat phase False Peace skips doesn't use up the pending skip either") {
        val driver = createDriver()
        val active = driver.activePlayer!!
        driver.give(active) { it.with(SkipNextCombatPhaseComponent()).with(SkipCombatPhasesComponent) }

        val steps = driver.recordStepsThroughTurn()
        steps shouldNotContain Step.DECLARE_ATTACKERS
        driver.pending(active) shouldBe 1
    }
})
