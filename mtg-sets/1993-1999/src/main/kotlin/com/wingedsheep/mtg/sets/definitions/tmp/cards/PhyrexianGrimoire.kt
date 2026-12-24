package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.CollectionFilter

val PhyrexianGrimoire = card("Phyrexian Grimoire") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Book"
    oracleText = "{4}, {T}: Target opponent chooses one of the top two cards of your graveyard. Exile that card and " +
        "put the other one into your hand."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        target(Targets.Opponent)
        effect = Effects.Pipeline {
            val graveyard = gather(Zone.GRAVEYARD)
            val (first, lower) = filterSplit(graveyard, CollectionFilter.LastAdded)
            val second = filter(lower, CollectionFilter.LastAdded)
            val cards = shufflePile(listOf(first, second))
            val (chosen, other) = chooseExactlySplit(1, cards, chooser = Chooser.TargetPlayer)
            exile(chosen)
            toHand(other)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "301"
        artist = "Doug Chaffee"
        flavorText = "Every page cost a life; every secret cost a thousand more."
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2fcf5b8a-563b-48d7-a874-e9c226192320.jpg?1783946602"
        ruling("2006-10-15", "It does not target the cards, but it targets the opponent. If you can’t target an opponent, you can’t activate this ability.")
        ruling("2004-10-04", "If there is only one card in your graveyard, it is exiled by the first part of the effect and you do not get to put any cards into your hand since the second part fails.")
    }
}
