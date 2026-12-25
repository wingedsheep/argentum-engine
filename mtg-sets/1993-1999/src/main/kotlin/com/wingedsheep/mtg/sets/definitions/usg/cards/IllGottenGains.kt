package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val IllGottenGains = card("Ill-Gotten Gains") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Exile Ill-Gotten Gains. Each player discards their hand, then returns up to three cards from " +
        "their graveyard to their hand."

    spell {
        selfExile()
        effect = Effects.Pipeline {
            val hands = collectFrom(Player.ActivePlayerFirst) { gather(Zone.HAND, Player.You) }
            discard(hands)
            val chosen = collectFrom(Player.ActivePlayerFirst) {
                chooseUpTo(3, gather(Zone.GRAVEYARD, Player.You))
            }
            move(chosen, CardDestination.ToZone(Zone.HAND))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "138"
        artist = "Greg Staples"
        flavorText = "Urza thought it a crusade. Xantcha knew it was a robbery."
        imageUri = "https://cards.scryfall.io/normal/front/8/2/826230ad-6b2b-42a0-9d6f-ed07d3554efd.jpg?1783946343"
        ruling("2004-10-04", "Players can get fewer than 3 cards if they want.")
    }
}
