package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Savage Silhouette
 * {2}{G}
 * Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature gets +2/+2 and has "{1}{G}: Regenerate this creature."
 *
 * The granted ability belongs to the enchanted creature, so `EffectTarget.Self` is that creature.
 */
val SavageSilhouette = card("Savage Silhouette") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +2/+2 and has \"{1}{G}: Regenerate this creature.\""

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(2, 2)
    }

    staticAbility {
        ability = GrantActivatedAbility(
            ability = ActivatedAbility(
                id = AbilityId.next(),
                cost = Costs.Mana("{1}{G}"),
                effect = Effects.Regenerate(EffectTarget.Self),
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "181"
        artist = "Dave Kendall"
        flavorText = "Some elves believe that their survival instincts are born of many cycles of reincarnation."
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b8547e0-2928-4edc-a15a-a613cb4d1eac.jpg?1783942131"
    }
}
