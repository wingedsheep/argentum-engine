package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * `SourceInZone` asks about the source as an **object** (CR 400.7), not as a card: a source that
 * changed zones after its ability went on the stack no longer counts, even when its card is in one
 * of the listed zones again. A move made by the resolving ability itself is followed.
 */
class SourceInZoneIdentityTest : FunSpec({

    val sentry = card("Zone Sentry") {
        manaCost = "{1}"
        typeLine = "Artifact Creature — Construct"
        power = 1
        toughness = 1
        activatedAbility {
            cost = Costs.Mana("{0}")
            effect = Effects.If(
                Conditions.SourceInZone(Zone.BATTLEFIELD, Zone.COMMAND),
                Effects.GainLife(1)
            )
        }
    }
    val selfBlinker = card("Self Blinker") {
        manaCost = "{1}"
        typeLine = "Artifact Creature — Construct"
        power = 1
        toughness = 1
        activatedAbility {
            cost = Costs.Mana("{0}")
            effect = Effects.Exile(EffectTarget.Self) then
                Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD) then
                Effects.If(Conditions.SourceInZone(Zone.BATTLEFIELD), Effects.GainLife(1))
        }
    }
    val blink = card("Test Blink") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.Exile(creature) then Effects.Move(creature, Zone.BATTLEFIELD)
        }
    }
    val banish = card("Test Recall to Command") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.Move(creature, Zone.COMMAND)
        }
    }

    /** Activates [source]'s ability, resolves [response] on it if given, then the ability. */
    fun lifeGained(source: String, response: String?, endZone: Zone): Int {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(sentry, selfBlinker, blink, banish))
        d.initMirrorMatch(deck = Deck.of("Island" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val id = d.putCreatureOnBattlefield(d.player1, source)
        val before = d.getLifeTotal(d.player1)

        val ability = d.legalActions(d.player1).map { it.action }
            .filterIsInstance<ActivateAbility>().first { it.sourceId == id }
        d.submit(ability).error shouldBe null
        if (response != null) {
            d.castSpell(d.player1, d.putCardInHand(d.player1, response), listOf(id)).error shouldBe null
            d.bothPass()
        }
        d.bothPass()

        d.state.stack.shouldBeEmpty()
        d.state.zones.filterKeys { it.zoneType == endZone }.values.flatten() shouldContain id
        return d.getLifeTotal(d.player1) - before
    }

    test("a source that stayed put counts") {
        lifeGained("Zone Sentry", response = null, endZone = Zone.BATTLEFIELD) shouldBe 1
    }

    test("a source that left and came back is a new object") {
        lifeGained("Zone Sentry", response = "Test Blink", endZone = Zone.BATTLEFIELD) shouldBe 0
    }

    test("a source that went from one listed zone to another is a new object") {
        lifeGained("Zone Sentry", response = "Test Recall to Command", endZone = Zone.COMMAND) shouldBe 0
    }

    test("a source its own ability exiled and returned is still found") {
        lifeGained("Self Blinker", response = null, endZone = Zone.BATTLEFIELD) shouldBe 1
    }
})
