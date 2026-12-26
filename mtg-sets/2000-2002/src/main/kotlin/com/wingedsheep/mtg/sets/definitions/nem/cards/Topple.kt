package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.CardNumericProperty


/**
 * Topple
 * {2}{W}
 * Sorcery
 * Exile target creature with the greatest power among creatures on the battlefield. (If two or more creatures are tied for greatest power, target any one of them.)
 */
val Topple = card("Topple") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Exile target creature with the greatest power among creatures on the battlefield. (If two or more creatures are tied for greatest power, target any one of them.)"
    spell {
        val greatestPower = DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature).maxPower()
        val t = target(TargetFilter.Creature.compareNumericProperty(
            CardNumericProperty.POWER, ComparisonOperator.EQ, greatestPower
        ))
        effect = Effects.Exile(t)
    }
    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "24"
        artist = "Daren Bader"
        flavorText = "\"Let all witness the fate of those who defy me.\"\n—Crovax"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a7c25c67-4214-4318-a718-7d351e713f80.jpg"
    }
}
