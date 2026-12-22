package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter

val Shadowbane = card("Shadowbane") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "The next time a source of your choice would deal damage to you and/or creatures you control this " +
        "turn, prevent that damage. If damage from a black source is prevented this way, you gain that " +
        "much life."

    spell {
        effect = Effects.PreventDamage(
            sources = PreventionSourceFilter.Chosen(),
            toGroup = GameObjectFilter.Creature.youControl(),
            alsoToYou = true,
            nextInstanceOnly = true,
            gainLifeFromColors = setOf(Color.BLACK)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "38"
        artist = "Douglas Shuler"
        flavorText = "Light creates shadow; light destroys shadow. Such is the transience of darkness."
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0fbe8fa5-5ca8-43ce-863e-61802126e485.jpg?1783947116"
        ruling("2008-08-01", "This only prevents damage the chosen source would deal to you or a creature you control. If the creature would deal damage to another player, a planeswalker, or a creature you don’t control, it does not get prevented.")
    }
}
