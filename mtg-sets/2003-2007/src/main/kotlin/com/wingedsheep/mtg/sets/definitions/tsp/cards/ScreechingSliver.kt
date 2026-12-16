package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

/**
 * Screeching Sliver
 * {U}
 * Creature — Sliver
 * 1/1
 * All Slivers have "{T}: Target player mills a card."
 *
 * "All Slivers" is the bare tribal noun — every Sliver *permanent*. The granted ability carries its
 * own target requirement, so the mill names a bound variable on the granted ability.
 */
val ScreechingSliver = card("Screeching Sliver") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Sliver"
    power = 1
    toughness = 1
    oracleText = "All Slivers have \"{T}: Target player mills a card.\""

    staticAbility {
        ability = GrantActivatedAbility(
            ability = ActivatedAbility(
                cost = Costs.Tap,
                effect = Patterns.Library.mill(1, EffectTarget.BoundVariable("target")),
                targetRequirements = listOf(TargetPlayer(id = "target"))
            ),
            filter = GroupFilter(GameObjectFilter.Permanent.withSubtype(Subtype.SLIVER))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "75"
        artist = "Stuart Griffin"
        flavorText = "\"What wears down my people most, I think, is not the danger, but the endless screeching outside our camp.\"\n—Merrik Aidar, Benalish patrol"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/313e71da-ce72-4976-8286-f4495ea56485.jpg"
    }
}
