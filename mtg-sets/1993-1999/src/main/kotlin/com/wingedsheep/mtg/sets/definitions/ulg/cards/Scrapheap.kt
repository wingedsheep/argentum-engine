package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Scrapheap = card("Scrapheap") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever an artifact or enchantment is put into your graveyard from the battlefield, you gain 1 " +
        "life."

    triggeredAbility {
        trigger = Triggers.a((GameObjectFilter.Artifact or GameObjectFilter.Enchantment).ownedByYou()).dies()
        effect = Effects.GainLife(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "132"
        artist = "Bradley Williams"
        flavorText = "Junk heaps have rats, but scrapheaps have goblins."
        imageUri = "https://cards.scryfall.io/normal/front/1/4/14aa4474-96a0-4c1d-a09d-73b9c1073b00.jpg?1783946221"
    }
}
