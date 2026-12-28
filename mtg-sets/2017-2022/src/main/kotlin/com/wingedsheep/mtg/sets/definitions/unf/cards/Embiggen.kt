package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

val Embiggen = card("Embiggen") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Until end of turn, target non-Brushwagg creature gets +1/+1 for each supertype, card type, and subtype it has."

    spell {
        val creature = target(TargetFilter.Creature.notSubtype(Subtype("Brushwagg")))
        val types = DynamicAmounts.propertyOf(creature, EntityNumericProperty.TypeLineCount)
        effect = Effects.ModifyStats(types, types, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "137"
        artist = "Tyler Walpole"
        flavorText = "\"Flea circus? No, flee circus!\""
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b759c27-9fb6-4c23-adc1-f6d3f3a0eb52.jpg?1783920556"
        ruling("2022-10-07", "Brushwaggs know what they did.")
        ruling("2022-10-07", "The bonus is calculated as Embiggen resolves. After that point, the bonus doesn’t change no matter what happens to the creature’s types.")
        ruling("2022-10-07", "Token is not a type, supertype, or subtype, so it won’t ever count toward Embiggen’s effect.")
        ruling("2022-10-07", "All subtypes count, including those that aren’t creature types. Good news for the Artifact Creature — Treasure Dogs out there.")
    }
}
