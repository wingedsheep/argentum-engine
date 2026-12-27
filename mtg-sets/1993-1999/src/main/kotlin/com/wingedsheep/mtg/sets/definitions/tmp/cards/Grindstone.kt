package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.RepeatCondition

val Grindstone = card("Grindstone") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}, {T}: Target player mills two cards. If two cards that share a color were milled this way, " +
        "repeat this process."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            repeatProcess {
                val milled = mill(2, t.asPlayer)
                val sharedColors = Color.entries.map { color ->
                    val matching = filter(milled, GameObjectFilter.Any.withColor(color, fixedColor = true))
                    Conditions.CompareAmounts(DynamicAmounts.distinctEntitiesIn(matching), ComparisonOperator.EQ, 2)
                }
                RepeatCondition.WhileCondition(Conditions.Any(*sharedColors.toTypedArray()))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "290"
        artist = "Greg Simanson"
        flavorText = "\"Memory is a burden that wears at the soul as weather wears at stone.\"\n—Crovax"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f4459187-de64-456f-bb66-56dea40d5c3e.jpg?1783946604"
        ruling("2024-04-12", "The process can repeat any number of times, as long as two cards that share a color are milled each time.")
        ruling("2004-10-04", "If the two cards are both colorless, then the effect does not repeat. It only repeats if both cards have at least one color and at least one color is shared between them.")
    }
}
