package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FeralFerocity = card("Feral Ferocity") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target creature gets +4/+4 until end of turn."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(4, 4, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "560"
        artist = "Kieran Yanner"
        flavorText = "\"The thoughts in my head, they go all animal. Eyesight turns blood red until nothing of me is left.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c957bbb7-0322-46d1-89e1-1a59515b3b1b.jpg?1783903095"
    }
}
