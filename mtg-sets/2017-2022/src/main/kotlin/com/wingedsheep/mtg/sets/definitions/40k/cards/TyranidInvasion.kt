package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val TyranidInvasion = card("Tyranid Invasion") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Create a number of 3/3 green Tyranid Warrior creature tokens with trample equal to the number of " +
        "opponents you have."

    spell {
        effect = Effects.CreateToken(
            power = 3, toughness = 3, count = DynamicAmounts.playerCount(Player.EachOpponent),
            creatureTypes = setOf("Tyranid", "Warrior"),
            colors = setOf(Color.GREEN),
            keywords = setOf(Keyword.TRAMPLE),
            imageUri = "https://cards.scryfall.io/normal/front/6/9/691979ab-e0d7-4e74-84da-77d09dc038a3.jpg?1783920658"
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "102"
        artist = "Games Workshop"
        flavorText = "By the time the Blood Angels descended from the heavens, Phodia was a city transformed. Miles of flesh-filled rivers fed into the central digestion pools and up into the hive fleet above."
        imageUri = "https://cards.scryfall.io/normal/front/7/0/7082df45-6c2f-4a92-8c73-a582e9ea1948.jpg?1783920868"
    }
}
