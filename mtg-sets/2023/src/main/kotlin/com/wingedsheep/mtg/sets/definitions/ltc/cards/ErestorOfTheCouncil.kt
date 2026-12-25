package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.IterationSpace

val ErestorOfTheCouncil = card("Erestor of the Council") {
    manaCost = "{1}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Elf Noble"
    power = 2
    toughness = 4
    oracleText = "Whenever players finish voting, each opponent who voted for a choice you voted for creates a " +
        "Treasure token. You scry X, where X is the number of opponents who voted for a choice you didn't " +
        "vote for. Draw a card."

    triggeredAbility {
        trigger = Triggers.votingFinished()
        effect = Effects.ForEachPlayer(CollectionSlot(IterationSpace.VOTED_TOGETHER).asPlayers, Effects.CreateTreasure()) then
            Effects.Scry(CollectionSlot(IterationSpace.VOTED_DIFFERENTLY).count) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "53"
        artist = "Syd Mills"
        flavorText = "\"There are but two courses: to hide the Ring forever; or to unmake it.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/e/de17d520-cb32-4fb1-830b-8494ea118e9b.jpg?1783916020"
        ruling("2023-06-16", "When Erestor of the Council's ability resolves, you'll draw a card at the end no matter how other players voted.")
        ruling("2023-06-16", "If an opponent has multiple votes, it's possible for them to count as both an opponent who voted for a choice you voted for and an opponent who voted for a choice you didn't vote for.")
    }
}
