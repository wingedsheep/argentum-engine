package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val YouCannotHideFromMe = card("You Cannot Hide from Me") {
    colorIdentity = ""
    typeLine = "Ongoing Scheme"
    oracleText = "(An ongoing scheme remains face up until it's abandoned.)\nAt the beginning of combat on your turn, up to one target creature gets +2/+2 and gains vigilance until end of turn. It can't be blocked this turn.\nAt the beginning of each opponent's end step, if that player has less than half their starting life total, abandon this scheme."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val creature = target(TargetFilter.Creature, optional = true)
        effect = Effects.ModifyStats(2, 2, creature) then
            Effects.GrantKeyword(Keyword.VIGILANCE, creature) then
            Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, creature)
    }

    triggeredAbility {
        trigger = Triggers.anOpponent.beginningOf(Step.END)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.lifeTotal(Player.ActivePlayer) * 2,
            ComparisonOperator.LT,
            DynamicAmounts.startingLifeTotal(Player.ActivePlayer)
        )
        effect = VariantEffects.abandonScheme()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "360"
        artist = "Allen Williams"
        imageUri = "https://cards.scryfall.io/normal/front/2/2/2273beae-1ae9-438a-84cb-00f206ad971e.jpg?1783909531"
        ruling("2024-09-20", "In a game with shared life totals (such as a game of Commander Archenemy), effects that reference a player's life total use the team's shared life total.")
    }
}
