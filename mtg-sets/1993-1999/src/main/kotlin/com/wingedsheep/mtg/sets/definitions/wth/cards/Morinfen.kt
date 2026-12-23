package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Morinfen = card("Morinfen") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Phyrexian Horror"
    power = 5
    toughness = 4
    oracleText = "Flying\n" +
        "Cumulative upkeep—Pay 1 life. (At the beginning of your upkeep, put an age counter on this " +
        "permanent, then sacrifice it unless you pay its upkeep cost for each age counter on it.)"

    keywords(Keyword.FLYING, Keyword.CUMULATIVE_UPKEEP)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.SourceInZone(Zone.BATTLEFIELD)
        effect = Effects.AddCounters(CounterType.AGE, 1, EffectTarget.Self) then
            Effects.PayOrSuffer(
                cost = Costs.pay.PayDynamicLife(DynamicAmounts.countersOnSelf(CounterType.AGE)),
                suffer = SacrificeSelfEffect
            )
        description = "Cumulative upkeep—Pay 1 life."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "75"
        artist = "Carl Critchlow"
        flavorText = "\"I looked into its eyes, and its soul was so empty I saw no reflection, no light there.\"\n—Crovax"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5006ad3-16ca-4be3-8d56-d4fe4e9e0a44.jpg?1783946732"
        ruling("2008-10-01", "Paying cumulative upkeep is always optional. If it’s not paid, the permanent with cumulative upkeep is sacrificed. Partial payments of the total cumulative upkeep cost can’t be made. For example, if a permanent with “cumulative upkeep {1}” has three age counters on it when its cumulative upkeep ability triggers, it gets another age counter and then its controller chooses to either pay {4} or sacrifice the permanent.")
    }
}
