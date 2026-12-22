package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val MobMentality = card("Mob Mentality") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has trample.\n" +
        "Whenever all non-Wall creatures you control attack, enchanted creature gets +X/+0 until end of " +
        "turn, where X is the number of attacking creatures."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE)
    }

    triggeredAbility {
        val nonWalls = GameObjectFilter.Creature.notSubtype(Subtype.WALL)
        trigger = Triggers.you.attacks(with = nonWalls)
        triggerRestriction = Conditions.CompareAmounts(
            DynamicAmounts.battlefield(Player.You, nonWalls.attacking()).count(),
            ComparisonOperator.EQ,
            DynamicAmounts.battlefield(Player.You, nonWalls).count()
        )
        effect = Effects.ModifyStats(
            DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.attacking()).count(),
            DynamicAmounts.fixed(0),
            EffectTarget.EnchantedCreature
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "88"
        artist = "Douglas Shuler"
        flavorText = "\"Why is loud stupidity so infectious?\"\n—Rana, Suq'Ata market fool"
        imageUri = "https://cards.scryfall.io/normal/front/e/4/e428d56a-9445-4e86-b281-656e2d251e0b.jpg?1783946987"
    }
}
