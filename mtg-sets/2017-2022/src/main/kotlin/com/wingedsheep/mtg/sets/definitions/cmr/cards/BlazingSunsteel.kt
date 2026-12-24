package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.targets.AnyTarget
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BlazingSunsteel = card("Blazing Sunsteel") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +1/+0 for each opponent you have.\n" +
        "Whenever equipped creature is dealt damage, it deals that much damage to any target.\n" +
        "Equip {4}"

    staticAbility {
        ability = GrantDynamicStats(Filters.EquippedCreature, DynamicAmounts.playerCount(), DynamicAmounts.fixed(0))
    }

    triggeredAbility {
        trigger = Triggers.attached.isDealtDamage()
        val t = target(AnyTarget())
        effect = Effects.DealDamage(DynamicAmounts.triggerDamageAmount(), t, damageSource = EffectTarget.TriggeringEntity)
    }

    equipAbility("{4}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "364"
        artist = "Tyler Jacobson"
        flavorText = "Wyleth emerged from the crater unscathed with the sun's fury trapped in his hands."
        imageUri = "https://cards.scryfall.io/normal/front/6/9/69d276fe-5f2b-41aa-80fa-64d3b60fd54f.jpg?1783928737"
        ruling("2020-11-10", "A creature can be dealt an amount of damage greater than its toughness. For example, if the equipped creature has 1 toughness and is dealt 3 damage, it deals 3 damage, not 1, to the chosen target.")
        ruling("2020-11-10", "If your life total is brought to 0 or less at the same time that the equipped creature is dealt damage, you lose the game before Blazing Sunsteel's middle ability goes on the stack.")
        ruling("2020-11-10", "Blazing Sunsteel is the source of the middle triggered ability, but the equipped creature is the source of the damage. For example, if the equipped creature is green, that ability can't target a permanent with protection from red, but it can target one with protection from green, though the damage would be prevented.")
        ruling("2020-11-10", "Opponents who have left the game aren't counted by Blazing Sunsteel's first ability.")
    }
}
