package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.effects.EntryCounter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HeroicReturn = card("Heroic Return") {
    manaCost = "{5}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "This spell costs {2} less to cast if a creature is attacking you.\n" +
        "Return target creature card from your graveyard to the battlefield. If a Hero enters this way, it " +
        "enters with two additional +1/+1 counters on it."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(CostReductionSource.FixedIfCreatureAttackingYou(2))
        )
    }

    spell {
        val t = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.Move(
            t, Zone.BATTLEFIELD, controllerOverride = EffectTarget.Controller, fromZone = Zone.GRAVEYARD,
            entryCounters = listOf(EntryCounter(CounterType.PLUS_ONE_PLUS_ONE, GameObjectFilter.Any.withSubtype("Hero"), DynamicAmounts.fixed(2)))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "David Seeley"
        flavorText = "\"If you knock me down, you'd better make sure you take me out.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/0/707e0b51-701b-4eb6-b721-19c21a3c4d90.jpg?1783903298"
    }
}
