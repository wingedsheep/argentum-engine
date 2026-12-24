package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Firestorm = card("Firestorm") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, discard X cards.\n" +
        "Firestorm deals X damage to each of X targets."

    additionalCost(Costs.additional.DiscardVariableCards())

    spell {
        target(Targets.AnyExactly(DynamicAmounts.xValue(), description = "X distinct targets"))
        effect = Effects.ForEachTarget(Effects.DealDamage(DynamicAmounts.xValue(), EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "101"
        artist = "Jeff Miracola"
        flavorText = "\"Glok loved storms! He'd sit an' watch an' laugh through the whole thing. I miss him.\"\n—Squee, goblin cabin hand"
        imageUri = "https://cards.scryfall.io/normal/front/e/6/e674aa8a-668a-4345-95ee-73a0b87bbcb1.jpg?1783946726"
        ruling("2008-04-01", "For example, if you discard four cards, you must target four different creatures and/or players. Firestorm will deal 4 damage to each of them.")
        ruling("2008-04-01", "The value of X can’t exceed the number of cards in your hand or the number of available legal targets, whichever is smaller. X can be 0.")
        ruling("2008-04-01", "The same permanent or player can’t be targeted more than once.")
    }
}
