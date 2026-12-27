package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Retaliate = card("Retaliate") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Destroy all creatures that dealt damage to you this turn."

    spell {
        effect = Effects.DestroyAll(GameObjectFilter.Creature.dealtDamageToSourceControllerThisTurn())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Vance Kovacs"
        flavorText = "The Auriok learned perseverance from their forebears. They learned justice from the leonin."
        imageUri = "https://cards.scryfall.io/normal/front/5/8/58acdda6-6754-46f2-ad68-f1580b8ab0dd.jpg?1783944409"
    }
}
