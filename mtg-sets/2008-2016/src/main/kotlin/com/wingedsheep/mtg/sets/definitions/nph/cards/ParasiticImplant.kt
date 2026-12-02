package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Parasitic Implant — New Phyrexia #67
 * {3}{B} · Enchantment — Aura
 *
 * The token doesn't depend on the sacrifice. It carries explicit art because New Phyrexia's token
 * was printed as "Myr", before the Phyrexian type, so the set's art sheet doesn't match by name.
 */
val ParasiticImplant = card("Parasitic Implant") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "At the beginning of your upkeep, enchanted creature's controller sacrifices it and you create a 1/1 colorless Phyrexian Myr artifact creature token."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.SacrificeTarget(EffectTarget.EnchantedCreature, sacrificedByItsController = true) then
            Effects.CreateToken(
                power = 1,
                toughness = 1,
                creatureTypes = setOf("Phyrexian", "Myr"),
                artifactToken = true,
                imageUri = "https://cards.scryfall.io/normal/front/5/c/5c087beb-99c0-403e-bb44-33cfc549a831.jpg?1783941286"
            )
        description = "At the beginning of your upkeep, enchanted creature's controller sacrifices it and " +
            "you create a 1/1 colorless Phyrexian Myr artifact creature token."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "67"
        artist = "Jason Felix"
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e34f1bf3-9f3a-47f0-9761-8b2356328a39.jpg?1783941311"
        ruling("2011-06-01", "The controller of Parasitic Implant will control the Myr token no matter who controlled and sacrificed the enchanted creature.")
    }
}
