package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val IwamoriOfTheOpenFist = card("Iwamori of the Open Fist") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Monk"
    power = 5
    toughness = 5
    oracleText = "Trample\n" +
        "When Iwamori enters, each opponent may put a legendary creature card from their hand onto the battlefield."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val chosen = collectFrom(Player.EachOpponent) {
                chooseUpTo(
                    1, gather(Zone.HAND, Player.You, GameObjectFilter.Creature.legendary()),
                    prompt = "Choose a legendary creature card to put onto the battlefield"
                )
            }
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "130"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/08c51fcf-ab5c-46fa-aa4b-14cd01c7a577.jpg?1783944184"
        ruling("2018-03-16", "When Iwamori's triggered ability resolves, first the player whose turn it is (if that player is an opponent) may choose a legendary creature card in hand without revealing it, then each other opponent in turn order may do the same, then all chosen cards are put onto the battlefield at the same time. ")
    }
}
