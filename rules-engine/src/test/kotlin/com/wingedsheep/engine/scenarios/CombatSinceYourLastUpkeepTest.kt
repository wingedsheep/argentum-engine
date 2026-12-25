package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SkipStepOrPhase
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
import com.wingedsheep.sdk.scripting.predicates.CombatDeed
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/** `StatePredicate.CombatSinceYourLastUpkeep`: which deeds are recorded, and when each player's window ends. */
class CombatSinceYourLastUpkeepTest : FunSpec({

    val extraUpkeep = card("Extra Upkeep Witness") {
        typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.you.beginningOf(Step.UPKEEP)
            effect = Effects.GainLife(1)
        }
    }
    val noUpkeep = card("No Upkeep") {
        typeLine = "Enchantment"
        staticAbility { ability = SkipStepOrPhase(TurnPart.UPKEEP_STEP) }
    }
    val timeStop = card("Free Time Stop") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell { effect = Effects.EndTheTurn }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(extraUpkeep, noUpkeep, timeStop))
        initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.bear(controller: EntityId) =
        putCreatureOnBattlefield(controller, "Grizzly Bears").also(::removeSummoningSickness)

    fun GameTestDriver.run(effect: Effect, targets: List<EntityId> = emptyList()) {
        val result = services.effectExecutorRegistry.execute(state, effect,
            EffectContext(sourceId = null, controllerId = player1, targets = targets.map { ChosenTarget.Permanent(it) }))
        result.error shouldBe null
        replaceState(result.state)
    }

    fun GameTestDriver.did(id: EntityId, player: EntityId, vararg deeds: CombatDeed) =
        services.predicateEvaluator.matches(state, state.projectedState, id,
            GameObjectFilter.Any.didSinceYourLastUpkeep(*deeds), PredicateContext(player))

    /** Every deed [player] sees [id] as having done. */
    fun GameTestDriver.deeds(id: EntityId, player: EntityId = player1) =
        CombatDeed.entries.filter { did(id, player, it) }.toSet()

    fun GameTestDriver.attackWith(attackers: List<EntityId>) {
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(activePlayer!!, attackers, getOpponent(activePlayer!!)).error shouldBe null
    }

    test("each deed is told apart, and any of the asked ones is enough") {
        val d = driver()
        val blocked = d.bear(d.player1)
        val loose = d.bear(d.player1)
        val blocker = d.bear(d.player2)
        val home = d.bear(d.player2)
        d.attackWith(listOf(blocked, loose))
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        d.declareBlockers(d.player2, mapOf(blocker to listOf(blocked))).error shouldBe null

        d.deeds(blocked) shouldBe setOf(CombatDeed.ATTACKED, CombatDeed.WAS_BLOCKED)
        d.deeds(loose) shouldBe setOf(CombatDeed.ATTACKED)
        d.deeds(blocker) shouldBe setOf(CombatDeed.BLOCKED)
        d.deeds(home) shouldBe emptySet()
        d.did(blocker, d.player1, CombatDeed.ATTACKED, CombatDeed.BLOCKED) shouldBe true
        d.did(loose, d.player1, CombatDeed.BLOCKED, CombatDeed.WAS_BLOCKED) shouldBe false
    }

    test("an effect that makes a creature block counts; entering blocking doesn't (CR 509.4)") {
        val d = driver()
        val attacker = d.bear(d.player1)
        val made = d.bear(d.player2)
        val entered = d.bear(d.player2)
        d.attackWith(listOf(attacker))
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        d.declareNoBlockers(d.player2).error shouldBe null
        val block = { entering: Boolean ->
            Effects.BecomeBlocking(EffectTarget.ContextTarget(0), EffectTarget.ContextTarget(1), entering)
        }
        d.run(block(true), listOf(entered, attacker))
        d.deeds(entered) shouldBe emptySet()
        d.deeds(attacker) shouldBe setOf(CombatDeed.ATTACKED, CombatDeed.WAS_BLOCKED)
        d.run(block(false), listOf(made, attacker))
        d.deeds(made) shouldBe setOf(CombatDeed.BLOCKED)
    }

    test("each player's window ends as their own upkeep does, whoever controls the creature") {
        val d = driver()
        val bear = d.bear(d.player1)
        d.attackWith(listOf(bear))
        d.passPriorityUntil(Step.UPKEEP, d.player2)
        d.did(bear, d.player2, CombatDeed.ATTACKED) shouldBe true
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player2)
        d.did(bear, d.player2, CombatDeed.ATTACKED) shouldBe false
        d.did(bear, d.player1, CombatDeed.ATTACKED) shouldBe true
        d.run(Effects.GainControl(EffectTarget.ContextTarget(0)), listOf(bear))
        d.did(bear, d.player1, CombatDeed.ATTACKED) shouldBe true
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player1)
        d.did(bear, d.player1, CombatDeed.ATTACKED) shouldBe false
    }

    test("an additional upkeep is a later upkeep, so the attack no longer counts in it") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, extraUpkeep.name)
        val bear = d.bear(d.player1)
        d.attackWith(listOf(bear))
        d.passPriorityUntil(Step.UPKEEP, d.player1)
        d.did(bear, d.player1, CombatDeed.ATTACKED) shouldBe true
        d.run(Effects.AddAdditionalUpkeepSteps(1, afterThisStep = true))
        val life = d.getLifeTotal(d.player1)
        d.bothPass() // the witness resolves
        d.getLifeTotal(d.player1) shouldBe life + 1
        d.bothPass() // on to the second upkeep, whose trigger waits on the stack
        d.state.step shouldBe Step.UPKEEP
        d.state.stack.size shouldBe 1
        d.did(bear, d.player1, CombatDeed.ATTACKED) shouldBe false
    }

    test("a skipped upkeep never happened, so the window stays open") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, noUpkeep.name)
        val bear = d.bear(d.player1)
        d.attackWith(listOf(bear))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player2)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player1)
        d.did(bear, d.player1, CombatDeed.ATTACKED) shouldBe true
    }

    test("an upkeep cut short by ending the turn still closes the window") {
        val d = driver()
        val bear = d.bear(d.player1)
        d.attackWith(listOf(bear))
        d.passPriorityUntil(Step.UPKEEP, d.player1)
        d.castSpell(d.player1, d.putCardInHand(d.player1, timeStop.name)).error shouldBe null
        d.bothPass()
        d.passPriorityUntil(Step.UPKEEP, d.player1)
        d.did(bear, d.player1, CombatDeed.ATTACKED) shouldBe false
    }

    test("a creature that left and came back is a new object") {
        val d = driver()
        val bear = d.bear(d.player1)
        d.attackWith(listOf(bear))
        d.run(MoveToZoneEffect(EffectTarget.SpecificEntity(bear), Zone.EXILE))
        d.run(MoveToZoneEffect(EffectTarget.SpecificEntity(bear), Zone.BATTLEFIELD))
        d.state.getBattlefield().contains(bear) shouldBe true
        d.deeds(bear) shouldBe emptySet()
    }
})
