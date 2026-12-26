package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val RobberFly = card("Robber Fly") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Insect"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "Whenever this creature becomes blocked, defending player discards all the cards in their hand, " +
        "then draws that many cards."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        effect = Effects.ForEachPlayer(Player.DefendingPlayer, Effects.Pipeline {
            val hand = gather(Zone.HAND, Player.You)
            discard(hand)
            run(Effects.DrawCards(hand.count))
        })
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "209"
        artist = "John Matson"
        flavorText = "In pursuit of the juicy fly, Squee stumbled on the hidden hangar."
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7d5cf073-2ba0-463e-bcd4-979ad18e28fc.jpg?1783945934"
        ruling("2004-10-04", "It triggers only once even if blocked by more than one creature.")
    }
}
