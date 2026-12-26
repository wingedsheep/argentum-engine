package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val RishadanCutpurse = card("Rishadan Cutpurse") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Pirate"
    power = 1
    toughness = 1
    oracleText = "When this creature enters, each opponent sacrifices a permanent of their choice unless they pay {1}."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            // Every payment and choice in turn order, then all the sacrifices together.
            val chosen = collectFrom(Player.EachOpponent) {
                val unpaid = runCollecting({ declined ->
                    Effects.MayPay(
                        cost = Effects.PayMana("{1}"),
                        then = Effects.Nothing,
                        otherwise = declined,
                        descriptionOverride = "You may pay {1}. If you don't, sacrifice a permanent of your choice."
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
        rarity = Rarity.COMMON
        collectorNumber = "93"
        artist = "Christopher Moeller"
        flavorText = "The bigger the purse, the greater the fool.\n—Rishadan saying"
        imageUri = "https://cards.scryfall.io/normal/front/9/4/947fc270-11e3-46cd-9086-e880a5845c79.jpg?1783945963"
    }
}
