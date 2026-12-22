package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val WindShear = card("Wind Shear") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Attacking creatures with flying get -2/-2 and lose flying until end of turn."

    spell {
        val flyers = GroupFilter(GameObjectFilter.Creature.attacking().withKeyword(Keyword.FLYING))
        effect = Effects.ForEachInGroup(flyers) { creature ->
            Effects.ModifyStats(-2, -2, creature) then Effects.RemoveKeyword(Keyword.FLYING, creature)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "125"
        artist = "John Matson"
        flavorText = "\"As the winds abated, there was a shower of dragonscales, then nothing more.\"\n—Azeworai, \"The Unruly Wind\""
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b8324f44-c7f5-41ee-bc8d-16822bd8942f.jpg?1783946979"
        ruling("2004-10-04", "The -2/-2 and loss of Flying both last until end of turn. The -2/-2 is not permanent.")
    }
}
