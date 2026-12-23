package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Thoughtleech = card("Thoughtleech") {
    manaCost = "{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever an Island an opponent controls becomes tapped, you may gain 1 life."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.withSubtype(Subtype.ISLAND).opponentControls()).becomesTapped()
        effect = Effects.May(Effects.GainLife(1))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "269"
        artist = "Mark Tedin"
        flavorText = "\"A resourceful mage has many sources of information. The best one is your foe.\"\n—Zur the Enchanter"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d8fe7f9d-644f-48d0-93fa-d9a536f1f755.jpg?1783947471"
    }
}
