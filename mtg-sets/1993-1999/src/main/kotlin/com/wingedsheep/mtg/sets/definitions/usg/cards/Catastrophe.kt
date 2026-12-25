package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Catastrophe = card("Catastrophe") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Destroy all lands or all creatures. Creatures destroyed this way can't be regenerated."

    spell {
        effect = Effects.May(
            effect = Effects.DestroyAll(GameObjectFilter.Land),
            otherwise = Effects.DestroyAll(GameObjectFilter.Creature, noRegenerate = true),
            prompt = "Destroy all lands? Choose No to destroy all creatures instead."
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Andrew Robinson"
        flavorText = "Radiant's eyes flashed. \"Go, then,\" the angel spat at Serra, \"and leave this world to those who truly care.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/9/294d21dc-5c76-4449-936f-9b7541d37c86.jpg?1783946377"
        ruling("2004-10-04", "You choose land or creatures when the spell resolves.")
    }
}
