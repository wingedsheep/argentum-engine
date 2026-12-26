package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val BargainingTable = card("Bargaining Table") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{X}, {T}: Draw a card. X is the number of cards in an opponent's hand."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        xDefinedAs = DynamicAmounts.cardsInYourHand()
        xPlayerChoices = Player.EachOpponent
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "288"
        artist = "Scott M. Fischer"
        flavorText = "Although it looks like a game, business around the table is deadly serious."
        imageUri = "https://cards.scryfall.io/normal/front/8/5/85da9395-42e9-4408-832d-74ea4b01256b.jpg?1783945915"
        ruling("2004-10-04", "You choose an opponent on announcement. This is not targeted, but a choice is still made. This choice is made before determining the value for X that is used in the cost.")
    }
}
