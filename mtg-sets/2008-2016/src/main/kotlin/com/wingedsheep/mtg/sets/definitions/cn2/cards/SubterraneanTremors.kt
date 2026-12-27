package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SubterraneanTremors = card("Subterranean Tremors") {
    manaCost = "{X}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Subterranean Tremors deals X damage to each creature without flying. If X is 4 or more, destroy all artifacts. If X is 8 or more, create an 8/8 red Lizard creature token."

    spell {
        val x = DynamicAmounts.xValue()
        effect = Patterns.Group.dealDamageToAll(x, GroupFilter(GameObjectFilter.Creature.withoutKeyword(Keyword.FLYING))) then
            Effects.If(Conditions.CompareAmounts(x, ComparisonOperator.GTE, 4), Effects.DestroyAll(GameObjectFilter.Artifact)) then
            Effects.If(Conditions.CompareAmounts(x, ComparisonOperator.GTE, 8), Effects.CreateToken(
                power = 8, toughness = 8,
                colors = setOf(Color.RED), creatureTypes = setOf("Lizard")
            ))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "58"
        artist = "Filip Burburan"
        flavorText = "The market is now closed."
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b9510b8-6601-4116-8713-ff7649c000eb.jpg?1783937345"
    }
}
