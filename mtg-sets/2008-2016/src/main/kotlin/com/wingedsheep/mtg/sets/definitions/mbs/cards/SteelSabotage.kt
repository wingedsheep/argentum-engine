package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Steel Sabotage
 * {U}
 * Instant
 * Choose one —
 * • Counter target artifact spell.
 * • Return target artifact to its owner's hand.
 */
val SteelSabotage = card("Steel Sabotage") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Choose one —\n• Counter target artifact spell.\n• Return target artifact to its owner's hand."

    spell {
        modal(chooseCount = 1) {
            mode("Counter target artifact spell") {
                target(TargetFilter(GameObjectFilter.Artifact, zone = Zone.STACK))
                effect = Effects.CounterSpell()
            }
            mode("Return target artifact to its owner's hand") {
                val t = target(TargetFilter.Artifact)
                effect = Effects.Move(t, Zone.HAND)
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "33"
        artist = "Daarken"
        flavorText = "\"You are hopelessly obsolete, my brothers. Come and join the Great Work.\"\n—Rhmir, Hand of the Augur"
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bb40de7c-1905-4615-844b-4abc231fb01e.jpg"
    }
}
