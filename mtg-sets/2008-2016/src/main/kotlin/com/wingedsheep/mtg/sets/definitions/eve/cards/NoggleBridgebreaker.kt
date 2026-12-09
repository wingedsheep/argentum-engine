package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Noggle Bridgebreaker
 * {2}{U/R}{U/R}
 * Creature — Noggle Rogue
 * 4/3
 * When this creature enters, return a land you control to its owner's hand.
 *
 * The bounce doesn't target: the land is chosen as the trigger resolves.
 */
val NoggleBridgebreaker = card("Noggle Bridgebreaker") {
    manaCost = "{2}{U/R}{U/R}"
    colorIdentity = "UR"
    typeLine = "Creature — Noggle Rogue"
    power = 4
    toughness = 3
    oracleText = "When this creature enters, return a land you control to its owner's hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val lands = gather(CardSource.BattlefieldMatching(filter = GameObjectFilter.Land, player = Player.You))
            val returned = chooseExactly(
                1,
                from = lands,
                prompt = "Return a land you control to its owner's hand",
                useTargetingUI = true
            )
            toHand(returned)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "107"
        artist = "Thomas M. Baxa"
        flavorText = "\"It's always funny till someone gets hurt. Then it's hilarious.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/4/545a52ed-b4d4-4972-940d-9daf07a488b1.jpg"
    }
}
