package com.wingedsheep.mtg.sets.definitions.onc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.OwnerDistribution

val GethsSummons = card("Geth's Summons") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Return up to one target creature card from your graveyard to the battlefield.\n" +
        "Corrupted — For each opponent who has three or more poison counters as you cast this spell, put " +
        "up to one target creature card from that player's graveyard onto the battlefield under your control."

    spell {
        targets(
            TargetFilter.CreatureInGraveyard,
            ownerDistribution = OwnerDistribution.UP_TO_ONE,
            otherOwnerCondition = Conditions.PoisonCountersAtLeast(3)
        )
        effect = Effects.ForEachTarget(Effects.Move(
            EffectTarget.ContextTarget(0), Zone.BATTLEFIELD,
            fromZone = Zone.GRAVEYARD, controllerOverride = EffectTarget.Controller
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Johann Bodin"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9cdab166-c0d2-45c4-8326-f4670cd7efd4.jpg?1783918160"
    }
}
