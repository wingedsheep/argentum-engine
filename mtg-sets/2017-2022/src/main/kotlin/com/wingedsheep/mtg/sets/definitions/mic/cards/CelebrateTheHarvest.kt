package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

val CelebrateTheHarvest = card("Celebrate the Harvest") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Search your library for up to X basic land cards, where X is the number of different powers among " +
        "creatures you control. Put those cards onto the battlefield tapped, then shuffle."

    spell {
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.BasicLand,
            count = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).distinctValues(CardNumericProperty.POWER),
            destination = SearchDestination.BATTLEFIELD,
            entersTapped = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Eelis Kyttanen"
        flavorText = "The Harvesttide dance is one of joyous abandon, a last revel before winter nights."
        imageUri = "https://cards.scryfall.io/normal/front/7/0/70432583-33c1-4d1a-bb94-765f6d71fed3.jpg?1783925375"
        ruling("2021-09-24", "Celebrate the Harvest looks at the creatures you control as it resolves to determine how many basic lands cards you can search for. For example, if you control a 1/1 creature and a 2/1 creature at that time, there are two different powers among creatures you control.")
    }
}
