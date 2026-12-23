package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KjeldoranEliteGuard = card("Kjeldoran Elite Guard") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 2
    oracleText = "{T}: Target creature gets +2/+2 until end of turn. When that creature leaves the battlefield this " +
        "turn, sacrifice this creature. Activate only during combat."

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(2, 2, creature) then Effects.CreateDelayedTrigger(
            trigger = Triggers.self.leaves(),
            watchedTarget = creature,
            fireOnce = true,
            effect = SacrificeSelfEffect
        )
        restrictions = listOf(
            ActivationRestriction.DuringPhase(Phase.COMBAT)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "34"
        artist = "Melissa A. Benson"
        flavorText = "The winged helms of the Guard are put on for pageants—but taken off for war."
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a73bc4b6-f7d0-494c-9e60-48279c11b7b6.jpg?1783947523"
    }
}
