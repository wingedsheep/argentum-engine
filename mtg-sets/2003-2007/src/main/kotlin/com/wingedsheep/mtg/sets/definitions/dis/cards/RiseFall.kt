package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RiseFall = card("Rise // Fall") {
    colorIdentity = "BRU"

    layout = CardLayout.SPLIT

    face("Rise") {
        manaCost = "{U}{B}"
        typeLine = "Sorcery"
        oracleText = "Return target creature card from a graveyard and target creature on the battlefield " +
            "to their owners' hands."

        spell {
            val creatureCard = target(TargetFilter.CreatureInGraveyard)
            val creature = target(TargetFilter.Creature)
            effect = Effects.ReturnToHand(creatureCard) then Effects.ReturnToHand(creature)
        }
    }

    face("Fall") {
        manaCost = "{B}{R}"
        typeLine = "Sorcery"
        oracleText = "Target player reveals two cards at random from their hand, then discards each nonland " +
            "card revealed this way."

        spell {
            val player = target(Targets.Player)
            effect = Effects.Pipeline {
                val revealed = chooseRandom(2, from = gather(Zone.HAND, player.asPlayer))
                reveal(revealed)
                discard(filter(revealed, GameObjectFilter.Nonland), player.asPlayer)
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "156"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a6bd585d-0155-4ed8-8b8a-9c0b7604e942.jpg?1783943383"
    }
}
