package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val BlightTitan = card("Blight Titan") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Giant"
    power = 6
    toughness = 6
    oracleText = "Deathtouch\n" +
        "Whenever this creature enters or attacks, mill two cards, then incubate X, where X is the number " +
        "of creature cards in your graveyard. (Create an Incubator token with X +1/+1 counters on it and " +
        "\"{2}: Transform this token.\" It transforms into a 0/0 Phyrexian artifact creature.)"

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Patterns.Library.mill(2) then Effects.Incubate(DynamicAmounts.creatureCardsInYourGraveyard())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Martin de Diego Sádaba"
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e00c55f4-676f-40dc-a7f7-a53f07dd3107.jpg?1783917285"
    }
}
