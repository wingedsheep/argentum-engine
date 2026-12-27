package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val AntarcticResearchBase = card("Antarctic Research Base") {
    colorIdentity = ""
    typeLine = "Plane — Earth"
    oracleText = "When you planeswalk to Antarctic Research Base and at the beginning of your upkeep, investigate.\nWhenever chaos ensues, put X +1/+1 counters on target creature you control, where X is the number of artifacts you control. It becomes a Plant in addition to its other types."

    triggeredAbility {
        trigger = Triggers.or(VariantTriggers.planeswalkTo(), Triggers.you.beginningOf(Step.UPKEEP))
        effect = Effects.Investigate()
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        val creature = target(TargetFilter.CreatureYouControl)
        val artifacts = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).count()
        effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, artifacts, creature) then
            Effects.AddCreatureType("Plant", creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "567"
        artist = "Erikas Perl"
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3cc61f60-2f9d-4f67-8390-62873b4b8ddb.jpg?1783914487"
        ruling("2023-10-13", "If you control no artifacts for the chaos ability, you will still choose a target creature you control, and it will still become a Plant in addition to its other types.")
    }
}
