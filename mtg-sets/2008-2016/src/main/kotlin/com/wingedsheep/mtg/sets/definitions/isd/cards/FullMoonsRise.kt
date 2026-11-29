package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Full Moon's Rise
 * {1}{G}
 * Enchantment
 *
 * Werewolf creatures you control get +1/+0 and have trample.
 * Sacrifice this enchantment: Regenerate all Werewolf creatures you control.
 *
 * The sacrifice ability is the Loxodon Hierarch shape: [Effects.ForEachInGroup] over the Werewolf
 * creatures you control, giving each its own regeneration shield. The sacrifice is a cost, so the
 * +1/+0 and trample are gone by the time the ability resolves — exactly what the ruling describes.
 */
val FullMoonsRise = card("Full Moon's Rise") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Werewolf creatures you control get +1/+0 and have trample.\n" +
        "Sacrifice this enchantment: Regenerate all Werewolf creatures you control."

    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 0,
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.WEREWOLF).youControl())
        )
    }

    staticAbility {
        ability = GrantKeyword(
            Keyword.TRAMPLE,
            GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.WEREWOLF).youControl())
        )
    }

    activatedAbility {
        cost = Costs.SacrificeSelf
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.WEREWOLF).youControl()),
            Effects.Regenerate(EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "180"
        artist = "Terese Nielsen"
        flavorText = "Some lycanthropes wish they could abandon their weak human shapes and revel in the power of the wolf."
        imageUri = "https://cards.scryfall.io/normal/front/0/2/02a35eac-b962-466e-a4da-a4010c68ef16.jpg?1783940920"
        ruling(
            "2011-09-22",
            "In order to regenerate Werewolves involved in combat, you must sacrifice Full Moon's Rise " +
                "before combat damage is assigned. This means they will lose the +1/+0 and trample " +
                "bonuses before combat damage assignment."
        )
    }
}
