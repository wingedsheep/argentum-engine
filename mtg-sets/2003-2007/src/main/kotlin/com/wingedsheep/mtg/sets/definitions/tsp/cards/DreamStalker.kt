package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Dream Stalker
 * {1}{U}
 * Creature — Illusion
 * 1/5
 * When this creature enters, return a permanent you control to its owner's hand.
 */
val DreamStalker = card("Dream Stalker") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 1
    toughness = 5
    oracleText = "When this creature enters, return a permanent you control to its owner's hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val yourPermanents = gather(CardSource.BattlefieldMatching(filter = GameObjectFilter.Permanent, player = Player.You))
            val returned = chooseExactly(
                1,
                from = yourPermanents,
                prompt = "Return a permanent you control to its owner's hand",
                useTargetingUI = true
            )
            toHand(returned)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "58"
        artist = "Brian Despain"
        flavorText = "What happens when it is the dream that wakes and the sleeper that fades into memory?"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a0e8fc8e-3b23-4275-b19b-43aa6a307619.jpg"
    }
}
