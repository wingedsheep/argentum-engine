package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessStatic
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SuperState = card("Super State") {
    manaCost = "{7}"
    typeLine = "Legendary Enchantment — Aura"
    oracleText = "Enchant creature you control\n" +
        "Enchanted creature has base power and toughness 9/9 and has flying, first strike, trample, and haste.\n" +
        "Whenever enchanted creature deals combat damage to an opponent, it deals that much damage to each other opponent."

    auraTarget = TargetObject(filter = TargetFilter.CreatureYouControl)
    staticAbility { ability = SetBasePowerToughnessStatic(9, 9) }
    for (keyword in listOf(Keyword.FLYING, Keyword.FIRST_STRIKE, Keyword.TRAMPLE, Keyword.HASTE)) {
        staticAbility { ability = GrantKeyword(keyword) }
    }

    triggeredAbility {
        trigger = Triggers.attached.dealsCombatDamage(Recipient.Opponent)
        // Use the creature that dealt the damage, even if the Aura has moved since combat.
        effect = Effects.ForEachPlayer(
            Player.EachOpponent,
            Effects.DealDamage(
                DynamicAmounts.conditional(Conditions.TriggeringPlayerIs(Player.You),
                    DynamicAmounts.fixed(0), DynamicAmounts.triggerDamageAmount()),
                EffectTarget.Controller, EffectTarget.DamageSource
            )
        )
        description = "Whenever enchanted creature deals combat damage to an opponent, it deals that much damage to each other opponent."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2081"
        artist = "Tracy Yardley"
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a6a39919-a521-4e96-a47a-e09ac4d783bf.jpg?1783906091"
    }
}
