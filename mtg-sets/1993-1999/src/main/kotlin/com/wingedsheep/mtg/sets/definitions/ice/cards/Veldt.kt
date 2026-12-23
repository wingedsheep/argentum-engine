package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.ManaColorSet

val Veldt = card("Veldt") {
    colorIdentity = "WG"
    typeLine = "Land"
    oracleText = "This land doesn't untap during your untap step if it has a depletion counter on it.\n" +
        "At the beginning of your upkeep, remove a depletion counter from this land.\n" +
        "{T}: Add {G} or {W}. Put a depletion counter on this land."

    staticAbility {
        ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name, GroupFilter.source())
        condition = Conditions.SourceHasCounter(CounterType.DEPLETION)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.RemoveCounters(CounterType.DEPLETION, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaOfChoice(ManaColorSet.Specific(setOf(Color.GREEN, Color.WHITE))) then
            Effects.AddCounters(CounterType.DEPLETION, 1, EffectTarget.Self)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "363"
        artist = "Bryon Wackwitz"
        imageUri = "https://cards.scryfall.io/normal/front/9/8/987534fb-74a9-46a3-805f-fe2fe2df4a90.jpg?1783947450"
    }
}
