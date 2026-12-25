package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val GimlisRecklessMight = card("Gimli's Reckless Might") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Creatures you control have haste.\n" +
        "Formidable — Whenever you attack, if creatures you control have total power 8 or greater, target " +
        "attacking creature you control fights up to one target creature you don't control."

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, GroupFilter.AllCreaturesYouControl)
    }

    triggeredAbility {
        trigger = Triggers.you.attacks()
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).sumPower(), ComparisonOperator.GTE, 8
        )
        val attacker = target(TargetFilter.CreatureYouControl.attacking())
        val other = target(TargetFilter(GameObjectFilter.Creature.youDontControl()), optional = true)
        effect = Effects.Fight(attacker, other)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "494"
        artist = "Jason Rainville"
        flavorText = "\"Never did I see an axe so wielded.\"\n—Aragorn"
        imageUri = "https://cards.scryfall.io/normal/front/3/6/36f85c90-08e9-42cd-9d5d-55f77d5544aa.jpg?1783914203"
        ruling("2023-11-03", "Gimli's Reckless Might's formidable ability checks the total power of creatures you control twice: once at the appropriate time to see if the ability will trigger, and again as the ability tries to resolve. If, at that time, the total power of creatures you control is no longer 8 or greater, the ability will have no effect.")
    }
}
