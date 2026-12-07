package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Lullmage Mentor — Zendikar #54 (canonical printing)
 * {1}{U}{U} · Creature — Merfolk Wizard · 2/2
 *
 * Whenever a spell or ability you control counters a spell, you may create a 1/1 blue Merfolk
 * creature token.
 * Tap seven untapped Merfolk you control: Counter target spell.
 *
 * The cost has no {T} symbol, so Lullmage Mentor itself may be one of the seven, and summoning-sick
 * Merfolk can be tapped to pay it. Its own ability countering a spell fires the token trigger.
 */
val LullmageMentor = card("Lullmage Mentor") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Wizard"
    power = 2
    toughness = 2
    oracleText = "Whenever a spell or ability you control counters a spell, you may create a 1/1 blue Merfolk creature token.\n" +
        "Tap seven untapped Merfolk you control: Counter target spell."

    triggeredAbility {
        trigger = Triggers.you.countersASpell()
        effect = Effects.May(
            Effects.CreateToken(
                power = 1,
                toughness = 1,
                colors = setOf(Color.BLUE),
                creatureTypes = setOf("Merfolk"),
                imageUri = "https://cards.scryfall.io/normal/front/f/b/fb1b292b-2da6-4601-9f93-5eb273ce3a50.jpg?1783942178"
            )
        )
    }

    activatedAbility {
        cost = Costs.TapPermanents(7, GameObjectFilter.Permanent.withSubtype("Merfolk"))
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterSpell()
        description = "Tap seven untapped Merfolk you control: Counter target spell."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "54"
        artist = "Jaime Jones"
        flavorText = "\"Many voices are needed to quiet this land.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e34de3df-3236-4281-a043-7583c76d89cc.jpg?1783942163"
    }
}
