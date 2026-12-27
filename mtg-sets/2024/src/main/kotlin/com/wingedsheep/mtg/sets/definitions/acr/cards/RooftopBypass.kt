package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val RooftopBypass = card("Rooftop Bypass") {
    manaCost = "{1}{U}{B}"
    colorIdentity = "BU"
    typeLine = "Enchantment"
    oracleText = "Whenever one or more nontoken creatures you control deal combat damage to a player, create a 1/1 black Assassin creature token with menace. (It can't be blocked except by two or more creatures.)"

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature.nontoken()).dealCombatDamageToAPlayer()
        effect = Effects.CreateToken(1, 1, setOf(Color.BLACK), setOf("Assassin"), keywords = setOf(Keyword.MENACE))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "298"
        artist = "Pablo Mendoza"
        flavorText = "There is always a path."
        imageUri = "https://cards.scryfall.io/normal/front/5/0/50aef0eb-5b11-49e8-b2b2-a9e0422f6e65.jpg?1783910890"
    }
}
