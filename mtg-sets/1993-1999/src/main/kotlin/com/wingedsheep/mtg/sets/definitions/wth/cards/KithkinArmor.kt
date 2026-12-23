package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val KithkinArmor = card("Kithkin Armor") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature can't be blocked by creatures with power 3 or greater.\n" +
        "Sacrifice this Aura: The next time a source of your choice would deal damage to enchanted " +
        "creature this turn, prevent that damage."

    auraTarget = TargetObject(filter = TargetFilter.Creature)
    staticAbility {
        ability = CantBeBlockedBy(GameObjectFilter.Creature.powerAtLeast(3), GroupFilter.attachedCreature())
    }

    activatedAbility {
        cost = Costs.SacrificeSelf
        effect = Effects.Pipeline {
            val source = chooseDamageSource()
            run(Effects.PreventDamage(
                target = EffectTarget.EnchantedCreature,
                sources = PreventionSourceFilter.Specific(source.asTarget),
                nextInstanceOnly = true
            ))
        }
        description = "Sacrifice this Aura: The next time a source of your choice would deal damage to enchanted creature this turn, prevent that damage."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "19"
        artist = "Charles Gillespie"
        imageUri = "https://cards.scryfall.io/normal/front/3/9/395e7882-0429-46aa-8e38-be707067c588.jpg?1783946748"
    }
}
