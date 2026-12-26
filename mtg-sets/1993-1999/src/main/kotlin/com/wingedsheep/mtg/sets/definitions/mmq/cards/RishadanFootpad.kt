package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val RishadanFootpad = card("Rishadan Footpad") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Pirate"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, each opponent sacrifices a permanent of their choice unless they pay {2}."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            // Every payment and choice in turn order, then all the sacrifices together.
            val chosen = collectFrom(Player.EachOpponent) {
                val unpaid = runCollecting({ declined ->
                    Effects.MayPay(
                        cost = Effects.PayMana("{2}"),
                        then = Effects.Nothing,
                        otherwise = declined,
                        descriptionOverride = "You may pay {2}. If you don't, sacrifice a permanent of your choice."
                    )
                }) { storePlayer() }
                val permanents = gather(
                    CardSource.ControlledPermanents(Player.You, GameObjectFilter.Permanent, forSacrifice = true)
                )
                chooseExactly(unpaid.count, permanents, prompt = "Choose a permanent to sacrifice", useTargetingUI = true)
            }
            sacrifice(chosen)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "94"
        artist = "Adam Rex"
        flavorText = "\"The best things in life are free. Money, for instance.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/9/493ee964-1a44-46a1-8606-90e215805483.jpg?1783945962"
    }
}
