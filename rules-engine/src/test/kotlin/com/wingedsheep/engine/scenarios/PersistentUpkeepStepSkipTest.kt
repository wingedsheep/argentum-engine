package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.StepChangedEvent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.player.AdditionalPhasesComponent
import com.wingedsheep.engine.state.components.player.AdditionalUpkeepStepsAfterStepComponent
import com.wingedsheep.engine.state.components.player.AdditionalUpkeepStepsComponent
import com.wingedsheep.engine.state.components.player.ExtraPhaseKind
import com.wingedsheep.engine.state.components.player.QueuedPhase
import com.wingedsheep.engine.state.components.player.SkippedTurnPartsComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SkipStepOrPhase
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Standing "skip your upkeep step": `SkipStepOrPhase(TurnPart.UPKEEP_STEP)`.
 *
 * CR 500.11 — a skipped step is proceeded past as though it didn't exist. CR 614.10 — one that has
 * started can no longer be skipped. CR 614.10a — anything scheduled for the "next" one waits for the
 * first that isn't skipped. CR 805.8 — a player's skip is their team's.
 */
class PersistentUpkeepStepSkipTest : FunSpec({

    val own = card("Own Upkeep Skip") {
        typeLine = "Artifact"
        staticAbility { ability = SkipStepOrPhase(TurnPart.UPKEEP_STEP) }
    }
    val everyone = card("Upkeep Hub") {
        typeLine = "Artifact"
        staticAbility { ability = SkipStepOrPhase(TurnPart.UPKEEP_STEP, Player.Each) }
    }
    // Skips while tapped, so a test can turn the skip on in the middle of an upkeep.
    val whileTapped = card("Tapped Upkeep Skip") {
        typeLine = "Artifact"
        staticAbility {
            condition = Conditions.SourceIsTapped
            ability = SkipStepOrPhase(TurnPart.UPKEEP_STEP)
        }
    }
    val witness = card("Upkeep Witness") {
        typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.you.beginningOf(Step.UPKEEP)
            effect = Effects.GainLife(1)
        }
    }
    val firstWitness = card("First Upkeep Witness") {
        typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.you.beginningOf(Step.UPKEEP)
            interveningIf = Conditions.IsFirstUpkeepStepOfTurn
            effect = Effects.GainLife(10)
        }
    }
    val buff = card("Upkeep Duration Buff") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.ModifyStats(2, 2, t, Duration.EndOfYourNextUpkeep)
        }
    }
    val untapWatcher = card("Untap Watcher") {
        typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.oneOrMore(GameObjectFilter.Permanent.youControl()).becomeUntapped()
            effect = Effects.GainLife(1)
        }
    }
    val cards = TestCards.all + listOf(untapWatcher, own, everyone, whileTapped, witness, firstWitness, buff)

    fun newDriver() = GameTestDriver().apply {
        registerCards(cards)
        initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("the step is never entered: no trigger, no step event, and the draw step follows untap") {
        val d = newDriver(); val me = d.player1
        d.putPermanentOnBattlefield(me, own.name)
        d.putPermanentOnBattlefield(me, witness.name)
        val land = d.putPermanentOnBattlefield(me, "Forest").also(d::tapPermanent)
        val life = d.getLifeTotal(me); val hand = d.getHandSize(me)

        val advanced = d.services.turnManager.advanceStep(d.state.copy(step = Step.UNTAP))
        advanced.state.step shouldBe Step.DRAW
        advanced.events.filterIsInstance<StepChangedEvent>().map { it.newStep }.distinct() shouldBe listOf(Step.DRAW)

        d.passPriorityUntil(Step.DRAW, me)
        d.getLifeTotal(me) shouldBe life
        d.getHandSize(me) shouldBe hand + 1
        d.state.getEntity(land)!!.has<TappedComponent>() shouldBe false
    }

    test("\"whenever you untap one or more permanents during your untap step\" still triggers, once") {
        val d = newDriver(); val me = d.player1
        d.putPermanentOnBattlefield(me, own.name)
        d.putPermanentOnBattlefield(me, untapWatcher.name)
        repeat(2) { d.putPermanentOnBattlefield(me, "Forest").also(d::tapPermanent) }
        val life = d.getLifeTotal(me)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player2)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, me)
        d.getLifeTotal(me) shouldBe life + 1
    }

    test("the skip covers only the players in scope") {
        val d = newDriver(); val me = d.player1; val other = d.player2
        val source = d.putPermanentOnBattlefield(me, own.name)
        d.putPermanentOnBattlefield(other, witness.name)
        val life = d.getLifeTotal(other)
        d.passPriorityUntil(Step.DRAW, other)
        d.getLifeTotal(other) shouldBe life + 1

        d.putPermanentOnBattlefield(me, everyone.name)
        d.passPriorityUntil(Step.DRAW, me)
        d.passPriorityUntil(Step.DRAW, other)
        d.getLifeTotal(other) shouldBe life + 1
        d.state.getBattlefield().contains(source) shouldBe true
    }

    test("a skip that starts during an upkeep doesn't undo it, but does skip the steps added after it") {
        val d = newDriver(); val me = d.player1
        val source = d.putPermanentOnBattlefield(me, whileTapped.name)
        d.putPermanentOnBattlefield(me, firstWitness.name)
        d.putPermanentOnBattlefield(me, witness.name)
        val life = d.getLifeTotal(me)
        d.passPriorityUntil(Step.UPKEEP, me)
        d.tapPermanent(source)
        d.replaceState(d.state.updateEntity(me) { it.with(AdditionalUpkeepStepsAfterStepComponent(2)) })
        d.passPriorityUntil(Step.DRAW, me)
        withClue("the upkeep under way ran its triggers once") { d.getLifeTotal(me) shouldBe life + 11 }
        d.state.getEntity(me)!!.has<AdditionalUpkeepStepsAfterStepComponent>() shouldBe false

        // That upkeep counted as the turn's first, though the skip was on as it ended.
        d.untapPermanent(source)
        d.replaceState(d.state.updateEntity(me) { it.with(AdditionalUpkeepStepsComponent(1)) })
        d.passPriorityUntil(Step.END, me)
        d.getLifeTotal(me) shouldBe life + 12
    }

    test("upkeeps added after a later phase are skipped, and the turn goes on to its end step") {
        val d = newDriver(); val me = d.player1
        d.putPermanentOnBattlefield(me, own.name)
        d.putPermanentOnBattlefield(me, witness.name)
        val life = d.getLifeTotal(me)
        d.replaceState(d.state.copy(step = Step.POSTCOMBAT_MAIN, phase = Step.POSTCOMBAT_MAIN.phase)
            .updateEntity(me) { it.with(AdditionalUpkeepStepsComponent(2)) })
        val result = d.services.turnManager.advanceStep(d.state)
        result.state.step shouldBe Step.END
        result.state.getEntity(me)!!.has<AdditionalUpkeepStepsComponent>() shouldBe false
        result.events.filterIsInstance<StepChangedEvent>().map { it.newStep } shouldBe listOf(Step.END)
        d.getLifeTotal(me) shouldBe life
    }

    test("an inserted beginning phase untaps, skips its upkeep and draws") {
        val d = newDriver(); val me = d.player1
        d.putPermanentOnBattlefield(me, own.name)
        d.passPriorityUntil(Step.DRAW, me) // past turn 1, whose draw the starting player skips
        val hand = d.getHandSize(me)
        d.replaceState(d.state.copy(step = Step.POSTCOMBAT_MAIN, phase = Step.POSTCOMBAT_MAIN.phase)
            .updateEntity(me) { it.with(AdditionalPhasesComponent(listOf(QueuedPhase(ExtraPhaseKind.BEGINNING)))) })
        val result = d.services.turnManager.advanceStep(d.state)
        result.state.step shouldBe Step.DRAW
        result.state.getHand(me).size shouldBe hand + 1
    }

    test("\"until the end of your next upkeep\" waits for an upkeep that happens") {
        val d = newDriver(); val me = d.player1
        val source = d.putPermanentOnBattlefield(me, own.name)
        val bear = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        d.castSpell(me, d.putCardInHand(me, buff.name), listOf(bear)).error shouldBe null
        d.bothPass()
        d.passPriorityUntil(Step.DRAW, me)
        d.state.projectedState.getPower(bear) shouldBe 4

        d.replaceState(d.state.removeFromZone(
            com.wingedsheep.engine.state.ZoneKey(me, com.wingedsheep.sdk.core.Zone.BATTLEFIELD), source))
        d.passPriorityUntil(Step.DRAW, d.player2)
        d.passPriorityUntil(Step.DRAW, me)
        d.state.projectedState.getPower(bear) shouldBe 2
    }

    test("a this-turn skip covers additional upkeeps too") {
        val d = newDriver(); val me = d.player1
        d.replaceState(d.state.copy(step = Step.POSTCOMBAT_MAIN, phase = Step.POSTCOMBAT_MAIN.phase).updateEntity(me) {
            it.with(AdditionalUpkeepStepsComponent(1)).with(SkippedTurnPartsComponent(setOf(TurnPart.UPKEEP_STEP)))
        })
        d.services.turnManager.advanceStep(d.state).state.step shouldBe Step.END
    }

    test("one teammate's skip is the team's in a shared team turn") {
        val d = GameTestDriver().apply { registerCards(cards) }
        val p = d.initMultiplayer(List(4) { Deck.of("Forest" to 40) },
            format = Format.TwoHeadedGiant(), teams = listOf(listOf(0, 1), listOf(2, 3)))
        val active = d.activePlayer!!
        val teammate = d.state.sharedTurnTeam(active).first { it != active }
        d.services.turnManager.advanceStep(d.state.copy(step = Step.UNTAP)).state.step shouldBe Step.UPKEEP
        d.putPermanentOnBattlefield(teammate, own.name)
        d.services.turnManager.advanceStep(d.state.copy(step = Step.UNTAP)).state.step shouldBe Step.DRAW
        p.size shouldBe 4
    }
})
