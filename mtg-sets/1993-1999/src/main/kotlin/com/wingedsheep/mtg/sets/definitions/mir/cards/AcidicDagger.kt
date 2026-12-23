package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AcidicDagger = card("Acidic Dagger") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{4}, {T}: Whenever target creature deals combat damage to a non-Wall creature this turn, destroy " +
        "that non-Wall creature. When the targeted creature leaves the battlefield this turn, sacrifice " +
        "this artifact. Activate only before blockers are declared."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.BeforeBlockersDeclared))
        val creature = target(TargetFilter.Creature)
        effect = Effects.CreateDelayedTrigger(
            trigger = Triggers.self.dealsCombatDamage(Recipient.Object(GameObjectFilter.Creature.notSubtype(Subtype.WALL))),
            watchedTarget = creature,
            effect = Effects.Destroy(EffectTarget.DamageRecipient)
        ) then Effects.CreateDelayedTrigger(
            trigger = Triggers.self.leaves(),
            watchedTarget = creature,
            effect = Effects.SacrificeTarget(EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "291"
        artist = "Stuart Beel"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6dfdea79-2a7c-489d-8466-e6090c2a0919.jpg?1783947045"
        ruling("2013-09-20", "If a turn has multiple combat phases, the ability can only be activated before the beginning of the Declare Blockers Step of the first combat phase in that turn.")
        ruling("2004-10-04", "Acidic Dagger does not affect the creature if all damage is prevented or redirected.")
    }
}
