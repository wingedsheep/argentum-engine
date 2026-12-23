package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val LostOrderOfJarkeld = card("Lost Order of Jarkeld") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    oracleText = "As this creature enters, choose an opponent.\n" +
        "Lost Order of Jarkeld's power and toughness are each equal to 1 plus the number of creatures the " +
        "chosen player controls."

    replacementEffect(EntersWithChoice(ChoiceType.OPPONENT))

    dynamicStats(
        DynamicAmounts.battlefield(Player.ChosenOpponent, GameObjectFilter.Creature).count(),
        powerOffset = 1,
        toughnessOffset = 1
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Andi Rusu"
        flavorText = "\"Let us remember brave Jarkeld and his troops, who perished in the Adarkar Wastes so long ago.\"\n—Halvor Arenson, Kjeldoran Priest"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0f8fe1e5-69d2-401f-97cb-3cc01064bad3.jpg?1783947521"
    }
}
