package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val FesteringWound = card("Festering Wound") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "At the beginning of your upkeep, you may put an infection counter on this Aura.\n" +
        "At the beginning of the upkeep of enchanted creature's controller, this Aura deals X damage to " +
        "that player, where X is the number of infection counters on this Aura."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(Effects.AddCounters(CounterType.INFECTION, 1, EffectTarget.Self))
    }

    triggeredAbility {
        trigger = Triggers.attached.beginningOf(Step.UPKEEP)
        effect = Effects.DealDamage(
            DynamicAmounts.countersOnSelf(CounterType.INFECTION),
            EffectTarget.PlayerRef(Player.TriggeringPlayer)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "61"
        artist = "Chippy & Matthew D. Wilson"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/927eed13-510b-4b06-811d-91a6a069cb8c.jpg?1783946073"
        ruling("2004-10-04", "If it is on your creature, you can decide whether to add a counter before or after it damages you.")
        ruling("2004-10-04", "Putting on a counter is optional. If you forget, you can't go back later even if it is something you usually do.")
    }
}
