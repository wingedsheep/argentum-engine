package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * [EffectTarget.SourceOfAbility]: "that permanent" in "if a permanent's ability is countered this
 * way, …" — the permanent a targeted activated or triggered ability came from, read before the
 * counter removes the ability from the stack. A spell, or an ability whose source is no longer on
 * the battlefield, names nothing.
 */
class SourceOfAbilityTest : FunSpec({

    // Teferi's Response's shape: counter target spell or ability; destroy the ability's source.
    val Ruin = card("Source Test Ruin") {
        manaCost = "{U}"
        typeLine = "Instant"
        spell {
            target(TargetFilter(GameObjectFilter.Any, zone = Zone.STACK))
            effect = Effects.Destroy(EffectTarget.SourceOfAbility()) then Effects.CounterSpellOrAbility()
        }
    }

    // Tishana's Tidebinder's shape: only a creature source is hit.
    val CreatureRuin = card("Source Test Creature Ruin") {
        manaCost = "{U}"
        typeLine = "Instant"
        spell {
            target(TargetFilter.ActivatedOrTriggeredAbilityOnStack)
            val source = EffectTarget.SourceOfAbility()
            effect = Effects.If(
                Conditions.EntityMatches(source, GameObjectFilter.Creature),
                Effects.Destroy(source),
            ) then Effects.CounterAbility()
        }
    }

    val Pinger = card("Source Test Pinger") {
        manaCost = "{1}"
        typeLine = "Creature — Construct"
        power = 1
        toughness = 1
        activatedAbility {
            cost = Costs.Free
            effect = Effects.GainLife(1)
        }
    }

    val Shrine = card("Source Test Shrine") {
        manaCost = "{1}"
        typeLine = "Enchantment"
        activatedAbility {
            cost = Costs.Free
            effect = Effects.GainLife(1)
        }
    }

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(Ruin, CreatureRuin, Pinger, Shrine))
        initMirrorMatch(deck = Deck.of("Island" to 40), startingLife = 20)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.respond(caster: EntityId, activator: EntityId, spell: String, stackObject: EntityId) {
        passPriority(activator)
        val card = putCardInHand(caster, spell)
        giveMana(caster, Color.BLUE, 1)
        castSpellWithTargets(caster, card, listOf(ChosenTarget.Spell(stackObject))).outcome shouldBe Outcome.Done
        bothPass()
    }

    test("an activated ability's source permanent is destroyed before the ability is countered") {
        val d = driver()
        val activator = d.activePlayer!!
        val caster = d.getOpponent(activator)
        val pinger = d.putCreatureOnBattlefield(activator, "Source Test Pinger")
        d.removeSummoningSickness(pinger)

        d.submit(ActivateAbility(activator, pinger, Pinger.activatedAbilities[0].id)).outcome shouldBe Outcome.Done
        d.respond(caster, activator, "Source Test Ruin", d.getTopOfStack()!!)

        d.stackSize shouldBe 0
        d.getLifeTotal(activator) shouldBe 20
        d.findPermanent(activator, "Source Test Pinger") shouldBe null
    }

    test("a source that left and returned since the activation is a new object and is spared") {
        val d = driver()
        val activator = d.activePlayer!!
        val caster = d.getOpponent(activator)
        // Cast for real, so it enters with the entry stamp an activation records.
        val pingerCard = d.putCardInHand(activator, "Source Test Pinger")
        d.giveColorlessMana(activator, 1)
        d.castSpell(activator, pingerCard).outcome shouldBe Outcome.Done
        d.bothPass()
        val pinger = d.findPermanent(activator, "Source Test Pinger")!!
        d.removeSummoningSickness(pinger)

        d.submit(ActivateAbility(activator, pinger, Pinger.activatedAbilities[0].id)).outcome shouldBe Outcome.Done
        val ability = d.getTopOfStack()!!
        // The activator flickers the Pinger in response (CR 400.7: it returns as a new object).
        val cloudshift = d.putCardInHand(activator, "Cloudshift")
        d.giveMana(activator, Color.WHITE, 1)
        d.castSpell(activator, cloudshift, listOf(pinger)).outcome shouldBe Outcome.Done
        d.bothPass()
        d.getTopOfStack() shouldBe ability

        d.respond(caster, activator, "Source Test Ruin", ability)

        d.stackSize shouldBe 0
        d.getLifeTotal(activator) shouldBe 20 // still countered
        d.findPermanent(activator, "Source Test Pinger") shouldNotBe null
    }

    test("a targeted spell has no source permanent: it is countered and nothing is destroyed") {
        val d = driver()
        val activator = d.activePlayer!!
        val caster = d.getOpponent(activator)
        val bystander = d.putCreatureOnBattlefield(activator, "Source Test Pinger")
        val bears = d.putCardInHand(activator, "Grizzly Bears")
        d.giveMana(activator, Color.GREEN, 2)
        d.castSpell(activator, bears).outcome shouldBe Outcome.Done

        d.respond(caster, activator, "Source Test Ruin", d.getTopOfStack()!!)

        d.stackSize shouldBe 0
        d.findPermanent(activator, "Grizzly Bears") shouldBe null
        d.findPermanent(activator, "Source Test Pinger") shouldBe bystander
    }

    test("EntityMatches reads the source's characteristics: a non-creature source is spared") {
        val d = driver()
        val activator = d.activePlayer!!
        val caster = d.getOpponent(activator)
        val shrine = d.putPermanentOnBattlefield(activator, "Source Test Shrine")

        d.submit(ActivateAbility(activator, shrine, Shrine.activatedAbilities[0].id)).outcome shouldBe Outcome.Done
        d.respond(caster, activator, "Source Test Creature Ruin", d.getTopOfStack()!!)

        d.stackSize shouldBe 0
        d.getLifeTotal(activator) shouldBe 20 // countered
        d.findPermanent(activator, "Source Test Shrine") shouldNotBe null
    }

    test("EntityMatches reads the source's characteristics: a creature source is hit") {
        val d = driver()
        val activator = d.activePlayer!!
        val caster = d.getOpponent(activator)
        val pinger = d.putCreatureOnBattlefield(activator, "Source Test Pinger")
        d.removeSummoningSickness(pinger)

        d.submit(ActivateAbility(activator, pinger, Pinger.activatedAbilities[0].id)).outcome shouldBe Outcome.Done
        d.respond(caster, activator, "Source Test Creature Ruin", d.getTopOfStack()!!)

        d.getLifeTotal(activator) shouldBe 20
        d.findPermanent(activator, "Source Test Pinger") shouldBe null
    }
})
