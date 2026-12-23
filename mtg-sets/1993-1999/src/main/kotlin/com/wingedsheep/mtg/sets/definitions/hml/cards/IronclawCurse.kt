package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanOnlyBlockCreaturesWith
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

val IronclawCurse = card("Ironclaw Curse") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets -0/-1.\n" +
        "Enchanted creature can't block creatures with power equal to or greater than the enchanted " +
        "creature's toughness."

    auraTarget = TargetObject(filter = TargetFilter.Creature)
    staticAbility {
        ability = ModifyStats(0, -1)
    }
    staticAbility {
        // The blocker is the source for predicates over its potential attackers.
        ability = CanOnlyBlockCreaturesWith(
            blockerFilter = GameObjectFilter.Creature.compareNumericProperty(
                CardNumericProperty.POWER, ComparisonOperator.LT, DynamicAmounts.sourceToughness()
            ),
            filter = GroupFilter.attachedCreature()
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "76"
        artist = "Dennis Detwiller"
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e796f0ff-4e7b-4849-b463-0aac860c72ea.jpg?1783947283"
    }
}
