package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val Sparkcaster = card("Sparkcaster") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Kavu"
    power = 5
    toughness = 3
    oracleText = "When this creature enters, return a red or green creature you control to its owner's hand.\n" +
        "When this creature enters, it deals 1 damage to target player or planeswalker."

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

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "126"
        artist = "Adam Rex"
        imageUri = "https://cards.scryfall.io/normal/front/d/a/daf442b3-fa39-4f6a-90a0-22dcd9df649c.jpg?1783945602"
        ruling("2004-10-04", "It probably won’t matter much, but you choose the order in which the two triggered abilities are placed on the stack.")
        ruling("2004-10-04", "You choose the creature to return on resolution of the triggered ability. This is not targeted.")
    }
}
