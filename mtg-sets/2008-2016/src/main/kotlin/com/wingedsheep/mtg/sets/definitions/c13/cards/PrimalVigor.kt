package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MultiplyTokenCreation
import com.wingedsheep.sdk.scripting.ScaleCounterPlacement
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

val PrimalVigor = card("Primal Vigor") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "If one or more tokens would be created, twice that many of those tokens are created instead.\n" +
        "If one or more +1/+1 counters would be put on a creature, twice that many +1/+1 counters are put " +
        "on that creature instead."

    replacementEffect(MultiplyTokenCreation(appliesTo = EventPattern.TokenCreationEvent(Player.Any)))
    replacementEffect(
        ScaleCounterPlacement(
            appliesTo = EventPattern.CounterPlacementEvent(
                counterType = CounterType.PLUS_ONE_PLUS_ONE,
                recipient = Recipient.Object(GameObjectFilter.Creature),
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "162"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/d/a/dafea0d1-6986-46b3-affc-1337ef564947.jpg?1783939657"
        ruling("2013-10-17", "If there are two Primal Vigors on the battlefield, the number of tokens or +1/+1 counters is four times the original number. If there are three on the battlefield, the number of tokens or +1/+1 counters is eight times the original number, and so on.")
        ruling("2013-10-17", "It doesn't matter who controls the tokens or the creature that the +1/+1 counters are being placed on.")
        ruling("2013-10-17", "Primal Vigor affects permanents that \"enter the battlefield with\" a certain number of counters. For example, if a creature would normally enter the battlefield with three +1/+1 counters on it, it will enter with six +1/+1 counters on it.")
        ruling("2023-09-01", "Everything that is specified by the effect creating the original token or tokens will also be true about the additional token or tokens created by Primal Vigor's replacement effect. For example, if an effect tells you to create a token \"tapped and attacking,\" the additional tokens will also be tapped and attacking.")
    }
}
