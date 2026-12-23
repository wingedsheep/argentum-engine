package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GazeOfPain = card("Gaze of Pain") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Until end of turn, whenever a creature you control attacks and isn't blocked, you may choose to " +
        "have it deal damage equal to its power to a target creature. If you do, it assigns no combat " +
        "damage this turn."

    spell {
        effect = Effects.CreateDelayedTrigger(
            trigger = Triggers.a(GameObjectFilter.Creature.youControl()).attacksAndIsntBlocked()
        ) {
            val creature = target(TargetFilter.Creature)
            val attacker = EffectTarget.TriggeringEntity
            effect = Effects.May(
                Effects.DealDamage(DynamicAmounts.powerOf(attacker), creature, damageSource = attacker) then
                    Effects.GrantKeyword(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE, attacker),
                descriptionOverride = "have that attacker deal damage equal to its power to the targeted creature " +
                    "instead of assigning combat damage this turn"
            )
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "128"
        artist = "Anson Maddocks"
        flavorText = "Remove the guardians to ensure your victory."
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48401643-ec4b-444a-8f9a-1a5ea471ff4a.jpg?1783947502"
        ruling("2013-04-15", "An ability that triggers when something “attacks and isn’t blocked” triggers in the declare blockers step after blockers are declared if (1) that creature is attacking and (2) no creatures are declared to block it. It will trigger even if that creature was put onto the battlefield attacking rather than having been declared as an attacker in the declare attackers step.")
    }
}
