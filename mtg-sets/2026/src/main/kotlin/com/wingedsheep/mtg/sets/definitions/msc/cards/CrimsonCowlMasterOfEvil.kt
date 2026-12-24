package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val CrimsonCowlMasterOfEvil = card("Crimson Cowl, Master of Evil") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Villain"
    power = 1
    toughness = 3
    oracleText = "Whenever one or more nontoken Villains you control attack a player, you create a 2/1 black " +
        "Villain creature token with menace. (It can't be blocked except by two or more creatures.)"

    triggeredAbility {
        trigger = Triggers.you.attacksAPlayer(GameObjectFilter.Creature.youControl().withSubtype("Villain").nontoken())
        effect = Effects.CreateToken(
            power = 2, toughness = 1, count = 1,
            creatureTypes = setOf("Villain"),
            colors = setOf(Color.BLACK),
            keywords = setOf(Keyword.MENACE),
            imageUri = "https://cards.scryfall.io/normal/front/c/d/cd76092f-0f5e-4890-996c-33f4f47c659c.jpg?1783902796"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "653"
        artist = "Miguel Mercado"
        flavorText = "\"My Masters of Evil is a *for-profit* organization, not a vendetta.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/8/58f35061-20d7-464a-a58d-8e07ed23fa27.jpg?1783903063"
    }
}
