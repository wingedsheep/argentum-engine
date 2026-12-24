package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val JeditOjanenMercenary = card("Jedit Ojanen, Mercenary") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Creature — Cat Mercenary"
    power = 3
    toughness = 3
    oracleText = "Whenever Jedit Ojanen or another legendary creature you control enters, you may pay {G}. If you " +
        "do, create a 2/2 green Cat Warrior creature token with forestwalk. (It can't be blocked as long " +
        "as defending player controls a Forest.)"

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.legendary().youControl()).enters()
        effect = Effects.MayPay(ManaCost.parse("{G}"), Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Cat", "Warrior"),
            colors = setOf(Color.GREEN),
            keywords = setOf(Keyword.FORESTWALK),
            imageUri = "https://cards.scryfall.io/normal/front/d/8/d886263e-9f46-4389-a543-947d6e51cb1a.jpg?1783921125"
        ))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "34"
        artist = "Ilse Gort"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/914a4923-18a6-4aa5-8510-b02e9dc7bb41.jpg?1783921463"
    }
}
