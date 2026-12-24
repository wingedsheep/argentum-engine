package com.wingedsheep.rules.support

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CardBuilder
import com.wingedsheep.sdk.dsl.SpellBuilder
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReplacementEffect
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import java.util.concurrent.atomic.AtomicInteger

/*
 * Purpose-built cards: each has only the ability under test, so a failure can't come from anything else.
 * Costs default to free and colorless. Names are generated, and matter only to the tests that pass one.
 */

private val serial = AtomicInteger()

private fun nameOr(name: String?, kind: String) = name ?: "$kind ${serial.incrementAndGet()}"

fun permanent(
    type: String,
    cost: String = "{0}",
    name: String? = null,
    text: CardBuilder.() -> Unit = {},
): CardDefinition = card(nameOr(name, type.substringAfterLast(' '))) {
    manaCost = cost
    typeLine = type
    text()
}

fun creature(
    power: Int,
    toughness: Int,
    vararg keywords: Keyword,
    cost: String = "{0}",
    type: String = "Creature — Bear",
    name: String? = null,
    text: CardBuilder.() -> Unit = {},
): CardDefinition = card(nameOr(name, "Creature")) {
    manaCost = cost
    typeLine = type
    this.power = power
    this.toughness = toughness
    keywords(*keywords)
    text()
}

fun artifact(cost: String = "{0}", text: CardBuilder.() -> Unit = {}) = permanent("Artifact", cost, text = text)

fun enchantment(cost: String = "{0}", text: CardBuilder.() -> Unit = {}) =
    permanent("Enchantment", cost, text = text)

/** An enchantment whose only text is one static ability. */
fun static(ability: StaticAbility) = enchantment { staticAbility { this.ability = ability } }

/** An enchantment with nothing but [effect]. */
fun replacing(effect: ReplacementEffect) = enchantment { replacementEffect(effect) }

fun land(type: String = "Land", name: String? = null, text: CardBuilder.() -> Unit = {}) =
    permanent(type, cost = "", name = name, text = text)

fun aura(cost: String = "{0}", enchants: TargetFilter = TargetFilter.Creature, text: CardBuilder.() -> Unit = {}) =
    permanent("Enchantment — Aura", cost) {
        auraTarget = TargetObject(filter = enchants)
        text()
    }

fun equipment(equip: String = "{0}", text: CardBuilder.() -> Unit = {}) =
    permanent("Artifact — Equipment", "{0}") {
        equipAbility(equip)
        text()
    }

fun planeswalker(loyalty: Int, text: CardBuilder.() -> Unit = {}) =
    permanent("Legendary Planeswalker — Jace", "{0}") {
        startingLoyalty = loyalty
        text()
    }

fun instant(cost: String = "{0}", type: String = "Instant", text: CardBuilder.() -> Unit = {}, spell: SpellBuilder.() -> Unit) =
    card(nameOr(null, "Instant")) {
        manaCost = cost
        typeLine = type
        text()
        spell(spell)
    }

fun sorcery(cost: String = "{0}", text: CardBuilder.() -> Unit = {}, spell: SpellBuilder.() -> Unit) =
    instant(cost, "Sorcery", text, spell)

/** `Any` as a filter reads badly at a call site; this is the same thing under a name that doesn't. */
val anything: GameObjectFilter get() = GameObjectFilter.Any
