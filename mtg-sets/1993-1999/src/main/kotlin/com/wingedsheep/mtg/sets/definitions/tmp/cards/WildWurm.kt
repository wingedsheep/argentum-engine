package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WildWurm = card("Wild Wurm") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Wurm"
    power = 5
    toughness = 4
    oracleText = "When this creature enters, flip a coin. If you lose the flip, return this creature to its owner's " +
        "hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.FlipCoin(lostEffect = Effects.ReturnToHand(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "212"
        artist = "Randy Elliott"
        flavorText = "Wurm heads appear\nWild wurm near\nWurm tails you see\nWild wurm flee"
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e5a1b213-cba0-4eca-b058-93f4fde717c8.jpg?1783946622"
    }
}
