package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val AnHavvaInn = card("An-Havva Inn") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "You gain X plus 1 life, where X is the number of green creatures on the battlefield."

    spell {
        val count = DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.withColor(Color.GREEN)).count()
        effect = Effects.GainLife(count + 1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "82"
        artist = "Brian Snõddy"
        flavorText = "\"The Inn was ever a steady source of good cheer and kindness. Greatly do I miss it, now that I am gone.\"\n—Ihsan's Shade"
        imageUri = "https://cards.scryfall.io/normal/front/e/f/eff4531f-d19d-44af-861a-33087197d21c.jpg?1783947281"
    }
}
