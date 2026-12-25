package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val QuantumEntanglement = card("Quantum Entanglement") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Flash\n" +
        "When this enchantment enters and at the beginning of your end step, you may pay {1}{W}. When you " +
        "do, exile target creature you control, then return that card to the battlefield under its owner's " +
        "control."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.you.beginningOf(Step.END))
        effect = Effects.ReflexiveTrigger(
            action = Effects.PayMana("{1}{W}"),
            optional = true,
        ) {
            val t = target(TargetFilter.CreatureYouControl)
            effect = Effects.Exile(t) then Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.EXILE)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "607"
        artist = "Ioannis Fiore"
        flavorText = "\"Mar-Vell is part of me now. Like I am of him.\"\n—Rick Jones"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/546e6506-e711-49d7-b9ad-e7791ec4264a.jpg?1783903079"
    }
}
