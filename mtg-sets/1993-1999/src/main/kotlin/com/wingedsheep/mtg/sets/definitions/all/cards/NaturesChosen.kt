package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val NaturesChosen = card("Nature's Chosen") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature you control\n" +
        "{0}: Untap enchanted creature. Activate only during your turn and only once each turn.\n" +
        "Tap enchanted creature: Untap target artifact, creature, or land. Activate only if enchanted " +
        "creature is white and untapped and only once each turn."

    auraTarget = TargetObject(filter = TargetFilter.CreatureYouControl)

    activatedAbility {
        cost = Costs.Free
        effect = Effects.Untap(EffectTarget.EnchantedCreature)
        restrictions = listOf(ActivationRestriction.OnlyDuringYourTurn, ActivationRestriction.OncePerTurn)
        description = "{0}: Untap enchanted creature. Activate only during your turn and only once each turn."
    }

    activatedAbility {
        cost = Costs.TapAttachedCreature
        val permanent = target(TargetFilter.anyOf(TargetFilter.Artifact, TargetFilter.Creature, TargetFilter.Land))
        effect = Effects.Untap(permanent)
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(
                Conditions.EntityMatches(EffectTarget.EnchantedCreature, GameObjectFilter.Creature.withColor(Color.WHITE).untapped())
            ),
            ActivationRestriction.OncePerTurn
        )
        description = "Tap enchanted creature: Untap target artifact, creature, or land. " +
            "Activate only if enchanted creature is white and untapped and only once each turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "97"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7bd0b831-9d7e-40ce-8514-e852daee1a9e.jpg?1783947169"
        ruling("2004-10-04", "It is put into the graveyard if you lose control of the creature.")
    }
}
