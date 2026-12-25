package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val WildMagicSurge = card("Wild Magic Surge") {
    manaCost = "{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Destroy target permanent an opponent controls. Its controller reveals cards from the top of their " +
        "library until they reveal a permanent card that shares a card type with that permanent. They put " +
        "that card onto the battlefield and the rest on the bottom of their library in a random order."

    spell {
        val t = target(TargetFilter(GameObjectFilter.Permanent.opponentControls()))
        effect = Effects.Pipeline {
            val controller = storePlayer(Player.ControllerOf("that permanent"))
            run(Effects.Destroy(t))
            val (found, cards) = gatherUntilMatch(GameObjectFilter.Permanent.sharingCardTypeWith(t), controller.asPlayers)
            reveal(cards)
            move(found, CardDestination.ToZone(Zone.BATTLEFIELD, controller.asPlayers))
            toLibraryBottom(exclude(cards, found), controller.asPlayers, CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "206"
        artist = "Dave Greco"
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c4c89d88-9d40-46b6-bee0-6bc2e2ca8ba1.jpg?1783922725"
    }
}
