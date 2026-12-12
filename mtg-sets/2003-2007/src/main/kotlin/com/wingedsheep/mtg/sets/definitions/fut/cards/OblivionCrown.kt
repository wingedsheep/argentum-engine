package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Oblivion Crown
 * {1}{B}
 * Enchantment — Aura
 *
 * Flash (You may cast this spell any time you could cast an instant.)
 * Enchant creature
 * Enchanted creature has "Discard a card: This creature gets +1/+1 until end of turn."
 *
 * The granted ability belongs to the creature, so its controller (not the Aura's) discards.
 */
val OblivionCrown = card("Oblivion Crown") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Flash (You may cast this spell any time you could cast an instant.)\n" +
        "Enchant creature\n" +
        "Enchanted creature has \"Discard a card: This creature gets +1/+1 until end of turn.\""

    keywords(Keyword.FLASH)

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = ActivatedAbility(
                id = AbilityId.next(),
                cost = Costs.DiscardCard,
                effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "73"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0cd5486b-c6f4-4cfc-9590-8ffc78b48b0a.jpg"
    }
}
