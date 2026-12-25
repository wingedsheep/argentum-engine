package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GavelOfTheRighteous = card("Gavel of the Righteous") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "At the beginning of combat on your turn, put a charge counter on this Equipment.\n" +
        "Equipped creature gets +1/+1 for each counter on this Equipment.\n" +
        "As long as this Equipment has four or more counters on it, equipped creature has double strike.\n" +
        "Equip—Pay {3} or remove a counter from this Equipment."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    val bonus = DynamicAmounts.countersOnSelf(null)

    staticAbility {
        ability = GrantDynamicStats(Filters.EquippedCreature, bonus, bonus)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.DOUBLE_STRIKE, Filters.EquippedCreature)
        condition = Conditions.SourceCounterCountAtLeast(null, 4)
    }

    equipAbility("{3}")

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(null)
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.AttachEquipment(t)
        isEquipAbility = true
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "83"
        artist = "Milivoj Ćeran"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97aa0173-ed1e-4b5a-a7a1-7d93dca8e189.jpg?1783923344"
    }
}
