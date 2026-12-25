package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ChillToTheBone = card("Chill to the Bone") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Destroy target nonsnow creature."

    spell {
        val creature = target(TargetFilter.Creature.nonsnow())
        effect = Effects.Destroy(creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "52"
        artist = "Jim Murray"
        flavorText = "\"Thick hides and layered armor won't help when I freeze you from the inside out.\"\n—Heidar, Rimewind master"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/312505d7-362e-43cf-bd23-28c248a8b7e1.jpg?1783943354"
    }
}
