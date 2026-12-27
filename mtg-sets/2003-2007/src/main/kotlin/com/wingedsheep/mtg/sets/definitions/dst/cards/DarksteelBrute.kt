package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val DarksteelBrute = card("Darksteel Brute") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Indestructible (Damage and effects that say \"destroy\" don't destroy this artifact.)\n" +
        "{3}: This artifact becomes a 2/2 Beast artifact creature until end of turn."

    keywords(Keyword.INDESTRUCTIBLE)

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Effects.BecomeCreature(
            power = 2, toughness = 2, creatureTypes = setOf("Beast"),
            addTypes = setOf(CardType.ARTIFACT.name)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "108"
        artist = "Nottsuo"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06125c05-a345-481d-bc7f-bf234b946b5b.jpg?1783944426"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
    }
}
