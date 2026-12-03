package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Contested War Zone — Mirrodin Besieged #144
 * Land
 *
 * Whenever a creature deals combat damage to you, that creature's controller gains control of
 * this land.
 * {T}: Add {C}.
 * {1}, {T}: Attacking creatures get +1/+0 until end of turn.
 *
 * - The trigger is Teysa, Envoy of Ghosts' `Triggers.a(Creature).dealsCombatDamage(Recipient.You)`:
 *   once per creature, binding the damage source as the triggering entity. "You" is the land's
 *   current controller (ruling), so the trigger follows the land as it changes hands.
 * - "That creature's controller" is `EffectTarget.ControllerOfTriggeringEntity`, which falls back to
 *   the creature's last-known controller if it has left the battlefield before resolution.
 * - The pump is Morale's shape: every attacking creature, not just yours (ruling).
 */
val ContestedWarZone = card("Contested War Zone") {
    typeLine = "Land"
    oracleText = "Whenever a creature deals combat damage to you, that creature's controller gains " +
        "control of this land.\n" +
        "{T}: Add {C}.\n" +
        "{1}, {T}: Attacking creatures get +1/+0 until end of turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).dealsCombatDamage(Recipient.You)
        effect = Effects.GiveControl(
            permanent = EffectTarget.Self,
            newController = EffectTarget.ControllerOfTriggeringEntity,
        )
        description = "Whenever a creature deals combat damage to you, that creature's controller " +
            "gains control of this land."
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        effect = Effects.ForEachInGroup(
            GroupFilter.AttackingCreatures,
            Effects.ModifyStats(1, 0, EffectTarget.IterationEntity)
        )
        description = "{1}, {T}: Attacking creatures get +1/+0 until end of turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "144"
        artist = "Scott Chou"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/bee9b696-5203-4235-9bdd-f2a389d69813.jpg?1783941360"
        ruling(
            "2011-06-01",
            "The last activated ability affects all attacking creatures, not just those you control."
        )
        ruling(
            "2011-06-01",
            "The word \"you\" in a permanent's trigger condition always refers to the permanent's current controller."
        )
        ruling("2011-06-01", "Gaining control of Contested War Zone doesn't cause it to tap or untap.")
        ruling(
            "2011-06-01",
            "In some multiplayer formats, creatures controlled by different players may deal combat damage " +
                "to you simultaneously. If this happens, you control each triggered ability and can put them " +
                "on the stack in any order. The last ability to resolve will determine who ends up " +
                "controlling Contested War Zone."
        )
    }
}
