package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Lashknife = card("Lashknife") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "If you control a Plains, you may tap an untapped creature you control rather than pay this " +
        "spell's mana cost.\n" +
        "Enchant creature\n" +
        "Enchanted creature has first strike."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.ZERO,
        additionalCosts = listOf(Costs.additional.TapPermanents(filter = GameObjectFilter.Creature)),
        condition = Conditions.YouControl(GameObjectFilter.Land.withSubtype("Plains"))
    )

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantKeyword(Keyword.FIRST_STRIKE)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "9"
        artist = "Hannibal King"
        flavorText = "Those it won't scare, it scars."
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd7451cc-4126-4518-a103-2558fa81323f.jpg?1783945844"
    }
}
