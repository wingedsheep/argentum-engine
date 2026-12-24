package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val CoilsOfTheMedusa = card("Coils of the Medusa") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +1/-1.\n" +
        "Sacrifice this Aura: Destroy all non-Wall creatures blocking enchanted creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility { ability = ModifyStats(1, -1) }

    activatedAbility {
        cost = Costs.SacrificeSelf
        effect = Effects.DestroyAll(
            GameObjectFilter.Creature.notSubtype(Subtype.WALL).blockingEntity(EffectTarget.EnchantedCreature)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "65"
        artist = "Darbury Stenderu"
        flavorText = "Serpentine locks shape ornate rocks."
        imageUri = "https://cards.scryfall.io/normal/front/5/0/502bfb38-4a37-4053-af20-d5606ffc67c8.jpg?1783946735"
    }
}
