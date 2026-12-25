package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PlanarCollapse = card("Planar Collapse") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, if there are four or more creatures on the battlefield, " +
        "sacrifice this enchantment and destroy all creatures. They can't be regenerated."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature).count(),
            ComparisonOperator.GTE, 4
        )
        effect = Effects.SacrificeTarget(EffectTarget.Self) then
            Effects.DestroyAll(GameObjectFilter.Creature, noRegenerate = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Mark Zug"
        flavorText = "With heavy heart, Urza doused one world's light to rekindle another's."
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee22cf3c-51b0-4790-ab13-985cbe900c3b.jpg?1783946249"
        ruling("2010-06-15", "If this card is not on the battlefield when the ability resolves, then you can’t sacrifice it. However, you still destroy all creatures.")
        ruling("2004-10-04", "This ability does not trigger at all if there are not 4 or more creatures on the battlefield. It also checks this at the start of resolution and does nothing if this is not still true.")
        ruling("2004-10-04", "The ability is not optional.")
    }
}
