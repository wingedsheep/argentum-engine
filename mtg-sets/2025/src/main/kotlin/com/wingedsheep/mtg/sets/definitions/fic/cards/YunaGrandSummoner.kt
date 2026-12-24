package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val YunaGrandSummoner = card("Yuna, Grand Summoner") {
    manaCost = "{1}{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Creature — Human Cleric"
    power = 1
    toughness = 5
    oracleText = "Grand Summon — {T}: Add one mana of any color. When you next cast a creature spell this turn, " +
        "that creature enters with two additional +1/+1 counters on it.\n" +
        "Whenever another permanent you control is put into a graveyard from the battlefield, if it had " +
        "one or more counters on it, you may put that number of +1/+1 counters on target creature."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana() then
            Effects.GrantNextSpellEntryCounters(count = 2)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Permanent.youControl()).leaves(to = Zone.GRAVEYARD)
        interveningIf = Conditions.TriggeringEntityHadCounters
        val t = target(TargetFilter.Creature)
        effect = Effects.May(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.lastKnownCounterCount(), t))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "8"
        artist = "Kevin Glint"
        imageUri = "https://cards.scryfall.io/normal/front/9/3/930da933-4263-40ff-96af-4bd9e797249e.jpg?1783906371"
        ruling("2025-06-06", "Yuna's last ability counts all counters that were on the permanent, not just +1/+1 counters.")
    }
}
