package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val KjeldoranGuard = card("Kjeldoran Guard") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 1
    toughness = 1
    oracleText = "{T}: Target creature gets +1/+1 until end of turn. When that creature leaves the battlefield this " +
        "turn, sacrifice this creature. Activate only during combat and only if defending player controls " +
        "no snow lands."

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(1, 1, creature) then Effects.CreateDelayedTrigger(
            trigger = Triggers.self.leaves(),
            watchedTarget = creature,
            fireOnce = true,
            effect = SacrificeSelfEffect
        )
        restrictions = listOf(
            ActivationRestriction.DuringPhase(Phase.COMBAT),
            ActivationRestriction.OnlyIfCondition(
                Exists(
                    player = Player.DefendingPlayer,
                    zone = Zone.BATTLEFIELD,
                    filter = GameObjectFilter.Land.snow(),
                    negate = true
                )
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "35"
        artist = "Anthony S. Waters"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bdf41f17-8f82-4a8c-adec-0f3804faff3b.jpg?1783947523"
    }
}
