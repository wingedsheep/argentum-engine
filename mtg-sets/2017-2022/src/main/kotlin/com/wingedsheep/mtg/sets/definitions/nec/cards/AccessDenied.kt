package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AccessDenied = card("Access Denied") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell. Create X 1/1 colorless Thopter artifact creature tokens with flying, where " +
        "X is that spell's mana value."

    spell {
        val t = target(TargetFilter.SpellOnStack)
        effect = Effects.Pipeline {
            val manaValue = storeNumber(DynamicAmounts.manaValueOf(t))
            run(Effects.CounterSpell())
            run(Effects.CreateToken(
                count = manaValue.amount, power = 1, toughness = 1,
                creatureTypes = setOf("Thopter"),
                keywords = setOf(Keyword.FLYING),
                artifactToken = true,
                imageUri = "https://cards.scryfall.io/normal/front/6/5/65dd4252-09d0-4666-8d80-10432265ae4a.jpg?1783923717"
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Johan Grenier"
        flavorText = "The Saiba Futurists guard their secret experiments with ever-evolving networks of cutting-edge defensive technology."
        imageUri = "https://cards.scryfall.io/normal/front/1/6/1642df77-6fe8-47cf-b750-ca4dd9b331ba.jpg?1783923996"
    }
}
