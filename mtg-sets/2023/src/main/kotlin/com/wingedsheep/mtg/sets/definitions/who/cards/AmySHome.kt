package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val AmySHome = card("Amy's Home") {
    colorIdentity = ""
    typeLine = "Plane — Earth"
    oracleText = "When you planeswalk to Amy's Home and at the beginning of your upkeep, you may exile a nonland card from your hand with a number of time counters on it equal to its mana value. If it doesn't have suspend, it gains suspend.\nWhenever chaos ensues, time travel. (For each suspended card you own and each permanent you control with a time counter on it, you may add or remove a time counter.)"

    triggeredAbility {
        trigger = Triggers.or(VariantTriggers.planeswalkTo(), Triggers.you.beginningOf(Step.UPKEEP))
        effect = Effects.Pipeline {
            val card = chooseUpTo(1, gather(Zone.HAND), filter = GameObjectFilter.Nonland)
            exile(card)
            ifNotEmpty(card) { run(Effects.Suspend(card.asTarget, DynamicAmounts.manaValueOf(card))) }
        }
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.TimeTravel()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "566"
        artist = "Filipe Pagliuso"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ac0615cc-860a-4fed-9e9c-4377ba8ed22a.jpg?1783914487"
    }
}
