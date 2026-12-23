package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AttackTax
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

val KoskunFalls = card("Koskun Falls") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "World Enchantment"
    oracleText = "At the beginning of your upkeep, sacrifice this enchantment unless you tap an untapped creature " +
        "you control.\n" +
        "Creatures can't attack you unless their controller pays {2} for each creature they control that's " +
        "attacking you."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Tap(GameObjectFilter.Creature),
            suffer = SacrificeSelfEffect
        )
        description = "At the beginning of your upkeep, sacrifice this enchantment unless you tap an untapped creature you control."
    }

    staticAbility {
        ability = AttackTax(amountPerAttacker = DynamicAmounts.fixed(2))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "55"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/04292a4e-8910-4911-a76d-4f2c3e15da33.jpg?1783947289"
        ruling("2014-02-01", "Unless some effect explicitly says otherwise, a creature that can't attack you can still attack a planeswalker you control.")
        ruling("2008-10-01", "This has the supertype world. When a world permanent enters, any world permanents that were already on the battlefield are put into their owners' graveyards. This is a state-based action called the \"world rule.\" The new world permanent stays on the battlefield. If two world permanents enter at the same time, they're both put into their owners' graveyards.")
        ruling("2007-02-01", "In the Two-Headed Giant format, you still only have to pay once per creature.")
    }
}
