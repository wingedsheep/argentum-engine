package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Draining Whelk — Time Spiral #57
 * {4}{U}{U} · Creature — Illusion · 1/1 · Rare
 *
 * Flash
 * Flying
 * When this creature enters, counter target spell. Put X +1/+1 counters on this creature, where X
 * is that spell's mana value.
 *
 * Counter first, then the counters, in printed order. X is read off the target *after* it has left
 * the stack: the mana-value amount on a spell target falls back to the departed spell's stack
 * snapshot (CR 608.2h), so an {X} spell keeps its announced X (Hurl into History's shape). A legal
 * target that can't be countered stays on the stack and is read live, so it still pays out; an
 * illegal target fizzles the whole trigger, so no counters are put (2021-03-19 rulings). If the
 * Whelk has left the battlefield, the counter still happens and the counters have nowhere to go.
 */
val DrainingWhelk = card("Draining Whelk") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 1
    toughness = 1
    oracleText = "Flash\nFlying\n" +
        "When this creature enters, counter target spell. Put X +1/+1 counters on this creature, " +
        "where X is that spell's mana value."

    keywords(Keyword.FLASH, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val spell = target(TargetFilter.SpellOnStack)
        effect = Effects.CounterSpell() then Effects.AddDynamicCounters(
            CounterType.PLUS_ONE_PLUS_ONE,
            DynamicAmounts.manaValueOf(spell),
            EffectTarget.Self,
        )
        description = "When this creature enters, counter target spell. Put X +1/+1 counters on this " +
            "creature, where X is that spell's mana value."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "57"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c559d326-b97b-43d9-b7c9-c09e1a0e9db6.jpg?1783943245"
        ruling(
            "2021-03-19",
            "If the target spell is an illegal target by the time Draining Whelk's ability tries to resolve, " +
                "the spell doesn't resolve. You don't put any counters on Draining Whelk. If the target is " +
                "legal but the spell can't be countered, you do put counters on Draining Whelk."
        )
        ruling(
            "2021-03-19",
            "Draining Whelk's ability counters the target spell even if you can't put counters on Draining " +
                "Whelk, most likely because Draining Whelk left the battlefield before the ability resolved."
        )
        ruling(
            "2021-03-19",
            "For spells with {X} in their mana costs, use the value chosen for X to determine the spell's " +
                "mana value."
        )
    }
}
