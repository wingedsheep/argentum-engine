package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DeadGone = card("Dead // Gone") {
    layout = CardLayout.SPLIT
    colorIdentity = "R"

    face("Dead") {
        manaCost = "{R}"
        typeLine = "Instant"
        oracleText = "Dead deals 2 damage to target creature."

        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.DealDamage(2, creature)
        }
    }

    face("Gone") {
        manaCost = "{2}{R}"
        typeLine = "Instant"
        oracleText = "Return target creature you don't control to its owner's hand."

        spell {
            val creature = target(TargetFilter.CreatureOpponentControls)
            effect = Effects.ReturnToHand(creature)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "113"
        artist = "Tomas Giorello"
        imageUri = "https://cards.scryfall.io/normal/front/9/6/96fd8d8e-8f2a-4240-bcb7-18f73fd47bd5.jpg?1783943145"
    }
}
