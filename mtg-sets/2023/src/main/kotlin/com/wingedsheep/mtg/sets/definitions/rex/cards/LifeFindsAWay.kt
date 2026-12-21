package com.wingedsheep.mtg.sets.definitions.rex.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val LifeFindsAWay = card("Life Finds a Way") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever a nontoken creature you control with power 4 or greater enters, populate. (Create a " +
        "token that's a copy of a creature token you control.)"

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().nontoken().powerAtLeast(4)).enters()
        effect = Effects.CreateTokenCopyOfChosenPermanent(GameObjectFilter.Creature.token())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "Inkognit"
        flavorText = "\"Life breaks free. It expands to new territories and crashes through barriers. Painfully, maybe even dangerously. But, uh, well there it is.\"\n—Ian Malcolm"
        imageUri = "https://cards.scryfall.io/normal/front/7/2/72137cda-ab1b-4bb7-9190-66a954c36e1e.jpg?1783913639"
    }
}
