package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val RelicRetriever = card("Relic Retriever") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Spirit Monkey"
    power = 2
    toughness = 1
    oracleText = "First strike\n" +
        "At the beginning of each end step, if a card left your graveyard this turn, create a Treasure " +
        "token. (It's an artifact with \"{T}, Sacrifice this token: Add one mana of any color.\")"

    keywords(Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.CardsLeftGraveyardThisTurn(1)
        effect = Effects.CreateTreasure()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Aldo Domínguez"
        flavorText = "Students working in the field for the first time learn the benefits of small, agile spirit statues over large, strong ones."
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a016463d-a0aa-44a5-97ca-17ff70c4eb95.jpg?1783903853"
        ruling("2026-03-20", "Relic Retriever's last ability will check as your end step starts to see if any cards have left your graveyard this turn. If none did, the ability won't trigger at all. It's not possible to remove cards from your graveyard during your end step in time to have the ability trigger.")
    }
}
