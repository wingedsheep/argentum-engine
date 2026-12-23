package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

/**
 * "When enchanted creature dies" / "leaves the battlefield" on an Aura, judged by where the host
 * went rather than by where it is now: a token host has ceased to exist (CR 704.5d) by the time its
 * Aura is put into the graveyard (CR 704.5m), and a card may have moved on.
 *
 * The dies Aura gains its controller 1 life and makes the creature's controller lose life equal to
 * its power, so each firing also shows the host's last-known power and controller (CR 608.2h).
 */
class AttachedHostDepartureTriggerTest : FunSpec({

    val diesAura = card("Test Dies Aura") {
        manaCost = "{0}"
        typeLine = "Enchantment — Aura"
        auraTarget = TargetObject(filter = TargetFilter.Creature)
        triggeredAbility {
            trigger = Triggers.attached.dies()
            effect = Effects.GainLife(1) then
                Effects.LoseLife(DynamicAmounts.triggeringPower(), EffectTarget.ControllerOfTriggeringEntity)
        }
    }
    val leavesAura = card("Test Leaves Aura") {
        manaCost = "{0}"
        typeLine = "Enchantment — Aura"
        auraTarget = TargetObject(filter = TargetFilter.Creature)
        triggeredAbility {
            trigger = Triggers.attached.leaves()
            effect = Effects.GainLife(1)
        }
    }
    val tokenMaker = card("Test Token Maker") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell {
            effect = Effects.CreateToken(power = 3, toughness = 3, colors = setOf(Color.GREEN), creatureTypes = setOf("Beast"))
        }
    }
    val exileInstead = card("Test Exile Instead") {
        manaCost = "{0}"
        typeLine = "Enchantment"
        replacementEffect(
            RedirectZoneChange(
                newDestination = Zone.EXILE,
                appliesTo = EventPattern.ZoneChangeEvent(filter = GameObjectFilter.Creature, to = Zone.GRAVEYARD),
            )
        )
    }

    fun targeted(name: String, filter: TargetFilter, effect: (EffectTarget) -> Effect): CardDefinition = card(name) {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell {
            val it = target(TargetObject(filter = filter))
            this.effect = effect(it)
        }
    }

    val destroy = targeted("Test Destroy", TargetFilter.Creature) { Effects.Destroy(it) }
    val burn = targeted("Test Burn", TargetFilter.Creature) { Effects.DealDamage(3, it) }
    val exile = targeted("Test Exile", TargetFilter.Creature) { Effects.Exile(it) }
    val bounce = targeted("Test Bounce", TargetFilter.Creature) { Effects.ReturnToHand(it) }
    val steal = targeted("Test Steal", TargetFilter.Creature) { Effects.GainControl(it) }
    val destroyEnchantment =
        targeted("Test Destroy Enchantment", TargetFilter.Enchantment) { Effects.Destroy(it) }
    val sweep = card("Test Sweep") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell { effect = Effects.DestroyAll(GameObjectFilter.Creature or GameObjectFilter.Enchantment) }
    }

    fun driver() = GameTestDriver().also {
        it.registerCards(
            TestCards.all + listOf(
                diesAura, leavesAura, tokenMaker, exileInstead, destroy, burn, exile, bounce, steal,
                destroyEnchantment, sweep,
            )
        )
        it.initMirrorMatch(Deck.of("Mountain" to 40))
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /** The active player casts [card], on [target] if given; it and anything it triggers resolve. */
    fun GameTestDriver.play(card: CardDefinition, target: EntityId? = null): EntityId {
        val me = activePlayer!!
        val id = putCardInHand(me, card.name)
        castSpell(me, id, listOfNotNull(target)).error shouldBe null
        repeat(4) { if (state.stack.isNotEmpty()) bothPass() }
        state.stack.size shouldBe 0
        return id
    }

    fun GameTestDriver.token(): EntityId {
        val before = getCreatures(activePlayer!!).toSet()
        play(tokenMaker)
        return getCreatures(activePlayer!!).single { it !in before }
    }

    fun GameTestDriver.lives() = getLifeTotal(activePlayer!!) to getLifeTotal(getOpponent(activePlayer!!))

    listOf("destroyed" to destroy, "dealt lethal damage" to burn, "destroyed along with the Aura" to sweep)
        .forEach { (how, removal) ->
            test("dies trigger fires for a token host $how") {
                val d = driver()
                val token = d.token()
                val aura = d.play(diesAura, token)
                if (removal == sweep) d.play(removal) else d.play(removal, token)
                d.state.getEntity(token).shouldBeNull()
                d.getGraveyard(d.activePlayer!!).contains(aura) shouldBe true
                d.lives() shouldBe (18 to 20)
            }

            test("dies trigger fires for a card host $how") {
                val d = driver()
                val host = d.putCreatureOnBattlefield(d.activePlayer!!, "Centaur Courser")
                d.play(diesAura, host)
                if (removal == sweep) d.play(removal) else d.play(removal, host)
                d.lives() shouldBe (18 to 20)
            }
        }

    test("a sweep that takes the Aura before its token host still fires the dies trigger") {
        val d = driver()
        val first = d.token()
        val aura = d.play(diesAura, first)
        val token = d.token()
        // Re-point the older Aura at the newer token, so the sweep reaches the Aura first.
        d.addComponent(first, AttachmentsComponent(emptyList()))
        d.addComponent(token, AttachmentsComponent(listOf(aura)))
        d.addComponent(aura, AttachedToComponent(token))
        d.play(sweep)
        d.state.getEntity(token).shouldBeNull()
        d.lives() shouldBe (18 to 20)
    }

    listOf("exiled" to exile, "returned to hand" to bounce).forEach { (how, removal) ->
        test("dies trigger doesn't fire for a token host $how, but a leaves trigger does") {
            val d = driver()
            val token = d.token()
            val dies = d.play(diesAura, token)
            d.play(leavesAura, token)
            d.play(removal, token)
            d.getGraveyard(d.activePlayer!!).contains(dies) shouldBe true
            withClue("only the leaves Aura's 1 life") { d.lives() shouldBe (21 to 20) }
        }
    }

    test("a host exiled instead of dying doesn't fire the dies trigger") {
        val d = driver()
        val token = d.token()
        d.play(exileInstead)
        d.play(diesAura, token)
        d.play(destroy, token)
        d.state.getEntity(token).shouldBeNull()
        d.lives() shouldBe (20 to 20)
    }

    test("destroying only the Aura fires neither trigger while the host stays") {
        val d = driver()
        val token = d.token()
        val dies = d.play(diesAura, token)
        val leaves = d.play(leavesAura, token)
        d.play(destroyEnchantment, dies)
        d.play(destroyEnchantment, leaves)
        d.getCreatures(d.activePlayer!!) shouldBe listOf(token)
        d.lives() shouldBe (20 to 20)
    }

    test("a stolen token host counts its last controller, not its owner") {
        val d = driver()
        val me = d.activePlayer!!
        val token = d.token()
        d.play(diesAura, token)
        // The opponent takes it on their own turn; the Aura stays with its controller.
        d.passPriorityUntil(Step.END)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.activePlayer shouldBe d.getOpponent(me)
        d.play(steal, token)
        d.play(destroy, token)
        d.getLifeTotal(me) shouldBe 21
        d.getLifeTotal(d.getOpponent(me)) shouldBe 17
    }
})
