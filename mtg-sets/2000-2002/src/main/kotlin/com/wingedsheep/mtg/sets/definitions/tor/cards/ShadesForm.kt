package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Shade's Form — Torment #81
 * {1}{B}{B} · Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature has "{B}: This creature gets +1/+1 until end of turn."
 * When enchanted creature dies, return that card to the battlefield under your control.
 *
 * The creature has the pump ability, so its controller activates it. "Your" in the last ability is
 * the Aura's controller, whoever owned or controlled the creature. That ability looks back in time
 * (CR 603.10a), so it also triggers when the Aura and the creature leave together. A card that has
 * since left the graveyard is a new object and isn't returned (CR 400.7).
 */
val ShadesForm = card("Shade's Form") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has \"{B}: This creature gets +1/+1 until end of turn.\"\n" +
        "When enchanted creature dies, return that card to the battlefield under your control."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Mana("{B}")
                effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
            },
            filter = GroupFilter.attachedCreature()
        )
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.TriggeringEntity, underYourControl = true)
        description = "When enchanted creature dies, return that card to the battlefield under your control."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "81"
        artist = "Clyde Caldwell"
        imageUri = "https://cards.scryfall.io/normal/front/4/4/449baad3-9a4a-4f5f-9e9f-02cc97ab71e6.jpg?1783945152"
    }
}
