package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val HornedKavu = card("Horned Kavu") {
    manaCost = "{R}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Kavu"
    power = 3
    toughness = 4
    oracleText = "When this creature enters, return a red or green creature you control to its owner's hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val candidates = gather(
                filter = GameObjectFilter.Creature.withAnyColor(Color.RED, Color.GREEN),
                player = Player.You
            )
            val returned = chooseExactly(
                1, from = candidates,
                prompt = "Return a red or green creature you control to its owner's hand",
                useTargetingUI = true
            )
            toHand(returned)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "110"
        artist = "Michael Sutfin"
        flavorText = "\"That didn't happen naturally,\" said Multani. \"Rath's overlay is interfering with the Æther itself.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ecd79fbf-626d-4549-917b-435f16b973d9.jpg?1783945606"
        ruling("2004-10-04", "You choose the creature to return on resolution of the triggered ability. This is not targeted.")
    }
}
