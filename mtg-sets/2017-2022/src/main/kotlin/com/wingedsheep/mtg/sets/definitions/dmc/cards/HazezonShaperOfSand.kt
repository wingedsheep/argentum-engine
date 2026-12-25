package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard

val HazezonShaperOfSand = card("Hazezon, Shaper of Sand") {
    manaCost = "{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Legendary Creature — Human Warrior"
    power = 3
    toughness = 3
    oracleText = "Desertwalk (This creature can't be blocked as long as defending player controls a Desert.)\n" +
        "You may play Desert lands from your graveyard.\n" +
        "Whenever a Desert you control enters, create two 1/1 red, green, and white Sand Warrior creature " +
        "tokens."

    keywords(Keyword.DESERTWALK)

    staticAbility {
        ability = MayCastFromGraveyard(GameObjectFilter.Land.withSubtype("Desert"), playsLands = true)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.withSubtype("Desert").youControl()).enters()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 2,
            creatureTypes = setOf("Sand", "Warrior"),
            colors = setOf(Color.RED, Color.GREEN, Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/1/2/124ea959-742a-4914-9bca-1075ccd0cb22.jpg?1783921126"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Bryan Sola"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/25869cd0-63da-4dfb-8870-221cdba276e2.jpg?1783921463"
        ruling("2022-09-09", "Hazezon doesn't allow you to activate abilities (such as cycling) of land cards in your graveyard.")
        ruling("2022-09-09", "Hazezon doesn't change the times when you can play those land cards. You can still play only one land per turn, and only during your main phase when you have priority and the stack is empty.")
    }
}
