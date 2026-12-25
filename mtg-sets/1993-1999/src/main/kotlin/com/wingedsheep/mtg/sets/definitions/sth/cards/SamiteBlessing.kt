package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SamiteBlessing = card("Samite Blessing") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has \"{T}: The next time a source of your choice would deal damage to target " +
        "creature this turn, prevent that damage.\""

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Tap
                val t = target(TargetFilter.Creature)
                effect = Effects.PreventDamage(
                    target = t,
                    sources = PreventionSourceFilter.Chosen(),
                    nextInstanceOnly = true
                )
            },
            filter = GroupFilter.attachedCreature()
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "13"
        artist = "Rebecca Guay"
        flavorText = "Knit bone, darn flesh, Stitch skin, weave breath.\n—Samite healing ritual"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3b21aa2e-df36-4101-89b6-515858f2ab88.jpg?1783946573"
    }
}
