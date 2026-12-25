package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SplitTheSpoils = card("Split the Spoils") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Exile up to five target permanent cards from your graveyard and separate them into two piles. An " +
        "opponent chooses one of those piles. Put that pile into your hand and the other into your " +
        "graveyard. (Piles can be empty.)"

    spell {
        target = TargetObject(filter = TargetFilter((GameObjectFilter.Permanent).ownedByYou(), zone = Zone.GRAVEYARD), count = 5, minCount = 0)
        effect = Effects.Pipeline {
            val cards = moveTracked(gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.EXILE))
            val (a, b) = chooseAnyNumberSplit(cards)
            val (chosen, other) = choosePile(a, b, chooser = Chooser.Opponent)
            toHand(chosen)
            toGraveyard(other)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "257"
        artist = "Edgar Sánchez Hidalgo"
        flavorText = "\"That half is yours. These halves are mine.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55893f8b-0fea-40a5-b96d-954c99938810.jpg?1783922701"
        ruling("2022-06-10", "You decide which opponent chooses the pile while resolving Split the Spoils.")
        ruling("2022-06-10", "A pile may have zero cards in it but, if your opponent chooses that pile, you put all the cards back into your graveyard.")
    }
}
