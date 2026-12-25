package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastWithoutPayingManaCost
import com.wingedsheep.sdk.scripting.predicates.CardPredicate

val DarksteelMonolith = card("Darksteel Monolith") {
    manaCost = "{8}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Indestructible\n" +
        "Once each turn, you may pay {0} rather than pay the mana cost for a colorless spell you cast from " +
        "your hand."

    keywords(Keyword.INDESTRUCTIBLE)

    staticAbility {
        ability = MayCastWithoutPayingManaCost(
            controllerOnly = true,
            spellFilter = GameObjectFilter.Any.withCardPredicate(CardPredicate.IsColorless),
            oncePerTurn = true,
            fromZones = setOf(Zone.HAND)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "743"
        artist = "Sergey Glushakov"
        flavorText = "Mirrodin's heart beats with Phyrexian oil."
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f5b7d3df-4e9b-422b-a88c-43650a67a9c6.jpg?1783915478"
        ruling("2023-07-28", "If you cast a card for an alternative cost of {0}, you can't pay any other alternative costs. You can, however, pay additional costs like kicker. If the card has any mandatory additional costs, you must pay those.")
        ruling("2023-07-28", "You must still follow any relevant timing rules for the colorless spell you cast from your hand.")
    }
}
