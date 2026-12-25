package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.FeasibilityCheck

val DruidicRitual = card("Druidic Ritual") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "You may mill three cards. Then return up to one creature card and up to one land card from your " +
        "graveyard to your hand. (To mill a card, put the top card of your library into your graveyard.)"

    spell {
        effect = Effects.May(Patterns.Library.mill(3), feasibility = FeasibilityCheck.HasCardsInZone(Zone.LIBRARY, count = 3)) then Effects.Pipeline {
            val grave = gather(Zone.GRAVEYARD)
            toHand(chooseUpTo(1, grave, filter = GameObjectFilter.Creature))
            toHand(chooseUpTo(1, grave, filter = GameObjectFilter.Land))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "227"
        artist = "Vincent Christiaens"
        flavorText = "Bone, root, and seed—the past, the present, and future in one handful of earth."
        imageUri = "https://cards.scryfall.io/normal/front/5/4/54935597-b5d0-476d-82f3-42a9201e4556.jpg?1783922715"
        ruling("2022-06-10", "The creature and/or land card you return doesn't need to be one of the cards you just milled. It can be any card that is in your graveyard at that time.")
        ruling("2022-06-10", "If you have fewer than three cards in your library, you can't choose to mill any cards this way.")
    }
}
