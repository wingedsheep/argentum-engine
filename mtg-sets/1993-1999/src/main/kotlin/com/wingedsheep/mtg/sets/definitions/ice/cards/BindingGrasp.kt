package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlEnchantedPermanent
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val BindingGrasp = card("Binding Grasp") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "At the beginning of your upkeep, sacrifice this Aura unless you pay {1}{U}.\n" +
        "You control enchanted creature.\n" +
        "Enchanted creature gets +0/+1."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.MayPay(
            cost = ManaCost.parse("{1}{U}"),
            then = Effects.Nothing,
            otherwise = Effects.SacrificeTarget(EffectTarget.Self)
        )
    }

    staticAbility {
        ability = ControlEnchantedPermanent
    }

    staticAbility {
        ability = ModifyStats(0, 1, GroupFilter.attachedCreature())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "60"
        artist = "Ruth Thompson"
        flavorText = "\"What I want, I take.\"\n—Gustha Ebbasdotter, Kjeldoran Royal Mage"
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b086186-5fbf-4ba7-af0d-ee3ad61d27bb.jpg?1783947517"
    }
}
