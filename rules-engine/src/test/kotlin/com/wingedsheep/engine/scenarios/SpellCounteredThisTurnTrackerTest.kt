package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.player.SpellsCounteredThisTurnComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

/**
 * The per-turn counter record behind `Conditions.SpellCounteredThisTurn` — each spell a spell or
 * ability countered (CR 701.6a), credited to the spell's caster together with the player who
 * controlled the countering spell or ability, whatever the countered spell's destination
 * (graveyard, hand, exile). A spell that resolves isn't recorded; the record clears at end of turn.
 */
class SpellCounteredThisTurnTrackerTest : FunSpec({
    val bear = card("Zero Bear") {
        manaCost = "{0}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
    }
    // A creature whose Adventure is a {0} instant: on the stack it is the instant (CR 715.3b).
    val storyBear = card("Story Bear") {
        manaCost = "{0}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
        adventure("Bear Tale") {
            manaCost = "{0}"
            typeLine = "Instant — Adventure"
            oracleText = "You gain 1 life."
            spell { effect = Effects.GainLife(1) }
        }
    }
    val counter = card("Zero Counter") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            target(TargetFilter.SpellOnStack)
            effect = Effects.CounterSpell()
        }
    }
    val remand = card("Zero Remand") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            target(TargetFilter.SpellOnStack)
            effect = Effects.CounterSpellToHand()
        }
    }
    val exileCounter = card("Zero Dissipate") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            target(TargetFilter.SpellOnStack)
            effect = Effects.CounterSpellToExile()
        }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(bear, storyBear, counter, remand, exileCounter))
        initMirrorMatch(Deck.of("Island" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /** The active player casts a Zero Bear; the opponent answers it with [counterName]. */
    fun GameTestDriver.castBearAndCounter(
        counterName: String,
        cardName: String = "Zero Bear",
        faceIndex: Int? = null,
    ): Pair<EntityId, EntityId> {
        val caster = activePlayer!!
        val responder = getOpponent(caster)
        val bearSpell = putCardInHand(caster, cardName)
        submit(CastSpell(caster, bearSpell, faceIndex = faceIndex)).error shouldBe null
        passPriority(caster)
        val counterCard = putCardInHand(responder, counterName)
        val cast = castSpellWithTargets(responder, counterCard, listOf(ChosenTarget.Spell(bearSpell)))
        withClue(cast.error ?: "casting $counterName failed") { cast.outcome shouldBe Outcome.Done }
        var guard = 0
        while (stackSize > 0 && guard++ < 20) bothPass()
        return bearSpell to responder
    }

    fun GameTestDriver.counteredBy(p: EntityId): List<EntityId> =
        state.getEntity(p)?.get<SpellsCounteredThisTurnComponent>()?.counters.orEmpty().map { it.counteredBy }

    test("a countered spell is recorded under its caster, with the countering spell's controller") {
        val d = driver(); val me = d.activePlayer!!
        val (bearSpell, opp) = d.castBearAndCounter("Zero Counter")
        d.getGraveyard(me).contains(bearSpell) shouldBe true
        d.counteredBy(me) shouldContainExactly listOf(opp)
        withClue("the counterer's own record is untouched — its Zero Counter resolved") {
            d.counteredBy(opp) shouldBe emptyList()
        }
        val record = d.state.getEntity(me)!!.get<SpellsCounteredThisTurnComponent>()!!.counters.single()
        withClue("matched as it existed on the stack") {
            record.spell.typeLine!!.isCreature shouldBe true
            record.spell.controllerId shouldBe me
            record.spell.name shouldBe "Zero Bear"
        }
    }

    test("a counter into its owner's hand is still a counter") {
        val d = driver(); val me = d.activePlayer!!
        val (bearSpell, opp) = d.castBearAndCounter("Zero Remand")
        d.getHand(me).contains(bearSpell) shouldBe true
        d.counteredBy(me) shouldContainExactly listOf(opp)
    }

    test("a counter into exile is still a counter") {
        val d = driver(); val me = d.activePlayer!!
        val (bearSpell, opp) = d.castBearAndCounter("Zero Dissipate")
        d.state.getZone(com.wingedsheep.engine.state.ZoneKey(me, Zone.EXILE)).contains(bearSpell) shouldBe true
        d.counteredBy(me) shouldContainExactly listOf(opp)
    }

    test("a countered Adventure is recorded as the instant it was on the stack, not the creature") {
        val d = driver(); val me = d.activePlayer!!
        val (_, opp) = d.castBearAndCounter("Zero Counter", cardName = "Story Bear", faceIndex = 0)
        d.counteredBy(me) shouldContainExactly listOf(opp)
        val spell = d.state.getEntity(me)!!.get<SpellsCounteredThisTurnComponent>()!!.counters.single().spell
        spell.typeLine!!.isInstant shouldBe true
        spell.typeLine!!.isCreature shouldBe false
    }

    test("a spell that resolves isn't recorded") {
        val d = driver(); val me = d.activePlayer!!
        d.castSpell(me, d.putCardInHand(me, "Zero Bear")).outcome shouldBe Outcome.Done
        d.bothPass()
        (d.findPermanent(me, "Zero Bear") != null) shouldBe true
        d.counteredBy(me) shouldBe emptyList()
    }

    test("the record clears at end of turn") {
        val d = driver(); val me = d.activePlayer!!
        val (_, opp) = d.castBearAndCounter("Zero Counter")
        d.counteredBy(me) shouldContainExactly listOf(opp)
        d.passPriorityUntil(Step.UPKEEP)
        d.counteredBy(me) shouldBe emptyList()
    }
})
