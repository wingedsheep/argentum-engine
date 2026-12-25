package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.ManaPayment

val BalduvianFallen = card("Balduvian Fallen") {
    manaCost = "{3}{B}"
    colorIdentity = "BR"
    typeLine = "Creature — Zombie"
    power = 3
    toughness = 5
    oracleText = "Cumulative upkeep {1} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "Whenever this creature's cumulative upkeep is paid, it gets +1/+0 until end of turn for each {B} or {R} " +
        "spent this way."

    cumulativeUpkeep(ManaCost.parse("{1}"), rewardedColors = setOf(Color.BLACK, Color.RED))

    triggeredAbility {
        trigger = Triggers.self.keywordCostPaid(Keyword.CUMULATIVE_UPKEEP)
        effect = Effects.ModifyStats(
            power = DynamicAmounts.manaOfColorSpent(Color.BLACK, ManaPayment.KEYWORD_COST) +
                DynamicAmounts.manaOfColorSpent(Color.RED, ManaPayment.KEYWORD_COST),
            toughness = DynamicAmount.Fixed(0),
            target = EffectTarget.Self
        )
        description = "Whenever this creature's cumulative upkeep is paid, it gets +1/+0 until end of turn for " +
            "each {B} or {R} spent this way."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "51"
        artist = "Dave Kendall"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6a52b952-6e3b-403b-b355-2af47a282ab6.jpg?1783943352"
        ruling("2008-10-01", "Paying cumulative upkeep is always optional. If it’s not paid, the permanent with cumulative upkeep is sacrificed. Partial payments of the total cumulative upkeep cost can’t be made. For example, if a permanent with “cumulative upkeep {1}” has three age counters on it when its cumulative upkeep ability triggers, it gets another age counter and then its controller chooses to either pay {4} or sacrifice the permanent.")
    }
}
