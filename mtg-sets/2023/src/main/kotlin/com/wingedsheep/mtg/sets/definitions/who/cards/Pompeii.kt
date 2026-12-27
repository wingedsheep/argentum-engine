package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Pompeii = card("Pompeii") {
    colorIdentity = ""
    typeLine = "Plane — Earth"
    oracleText = "When you planeswalk to Pompeii and at the beginning of your upkeep, put an eruption counter on it.\nWhenever you roll a blank on the planar die, scry 2. Then put an eruption counter on Pompeii.\nWhen chaos ensues, Pompeii deals damage to each creature and each player equal to the number of eruption counters on Pompeii. Each player sacrifices a land of their choice. Then planeswalk."

    triggeredAbility {
        trigger = Triggers.or(VariantTriggers.planeswalkTo(), Triggers.you.beginningOf(Step.UPKEEP))
        effect = Effects.AddCounters(CounterType.ERUPTION, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = VariantTriggers.planarDieBlank()
        effect = Effects.Scry(2) then Effects.AddCounters(CounterType.ERUPTION, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        val damage = DynamicAmounts.countersOnSelf(CounterType.ERUPTION)
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreatures,
            Effects.DealDamage(damage, EffectTarget.IterationEntity),
        ) then Effects.DealDamage(damage, EffectTarget.PlayerRef(Player.Each)) then Effects.Pipeline {
            val lands = collectFrom(Player.ActivePlayerFirst) {
                chooseExactly(1, gather(GameObjectFilter.Land.youControl()), prompt = "Sacrifice a land")
            }
            sacrifice(lands)
            run(VariantEffects.planeswalk())
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "595"
        artist = "Logan Feliciano"
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a549ee7a-276b-45eb-a2c7-f74c85dc6a0d.jpg?1783914452"
    }
}
