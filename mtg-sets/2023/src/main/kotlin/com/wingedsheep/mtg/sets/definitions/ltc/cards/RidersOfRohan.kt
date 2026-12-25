package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val RidersOfRohan = card("Riders of Rohan") {
    manaCost = "{3}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Creature — Human Knight"
    power = 4
    toughness = 4
    oracleText = "When this creature enters, create two 2/2 red Human Knight creature tokens with trample and haste.\n" +
        "Dash {4}{R}{W} (You may cast this spell for its dash cost. If you do, it gains haste, and it's " +
        "returned from the battlefield to its owner's hand at the beginning of the next end step.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 2,
            creatureTypes = setOf("Human", "Knight"),
            colors = setOf(Color.RED),
            keywords = setOf(Keyword.TRAMPLE, Keyword.HASTE),
            imageUri = "https://cards.scryfall.io/normal/front/4/9/491fc1c3-a46e-4cfd-a749-57f4c96f6aea.jpg?1783916057"
        )
    }

    keywordAbility(KeywordAbility.dash("{4}{R}{W}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "67"
        artist = "Stanislav Sherbakov"
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e76a2b11-a087-42cf-8356-ef9edbac244a.jpg?1783916016"
        ruling("2023-06-16", "You don't have to attack with the creature with dash unless another ability says you do.")
        ruling("2023-06-16", "If you pay the dash cost to cast a creature spell, that card will be returned to its owner's hand only if it's still on the battlefield when its triggered ability resolves. If it dies or goes to another zone before then, it will stay where it is.")
        ruling("2023-06-16", "If a creature enters the battlefield as a copy of or becomes a copy of a creature whose dash cost was paid, the copy won't have haste and won't be returned to its owner's hand.")
    }
}
