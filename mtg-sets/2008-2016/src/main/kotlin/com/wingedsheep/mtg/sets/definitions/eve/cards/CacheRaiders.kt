package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Cache Raiders
 * {3}{U}{U}
 * Creature — Merfolk Rogue
 * 4/4
 * At the beginning of your upkeep, return a permanent you control to its owner's hand.
 *
 * Not targeted: the permanent is chosen on resolution from what you control then, and Cache
 * Raiders itself is a legal choice.
 */
val CacheRaiders = card("Cache Raiders") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Rogue"
    power = 4
    toughness = 4
    oracleText = "At the beginning of your upkeep, return a permanent you control to its owner's hand."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val yourPermanents = gather(
                CardSource.BattlefieldMatching(
                    filter = GameObjectFilter.Permanent,
                    player = Player.You,
                )
            )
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
        rarity = Rarity.UNCOMMON
        collectorNumber = "18"
        artist = "Pete Venters"
        flavorText = "What the current doesn't take, they do."
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe945308-f103-4d36-b279-98102e3de123.jpg"
    }
}
