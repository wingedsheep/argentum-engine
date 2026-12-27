package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

val GangUp = card("Gang Up") {
    manaCost = "{X}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Assist (Another player can pay up to {X} of this spell's cost. You choose the value of X.)\n" +
        "Destroy target creature with power X or less."

    keywords(Keyword.ASSIST)

    spell {
        val creature = target(
            TargetFilter(
                GameObjectFilter.Creature.compareNumericProperty(
                    CardNumericProperty.POWER, ComparisonOperator.LTE, DynamicAmounts.xValue()
                )
            )
        )
        effect = Effects.Destroy(creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "47"
        artist = "Aaron Miller"
        flavorText = "\"Well, who do we have here, Gorm?\"\n\"No one, Virtus. No one at all.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10d01449-3e4e-44ef-90aa-9489c86c57df.jpg?1783934862"
        ruling("2018-06-08", "Only the generic mana portion of a spell’s cost can be paid with assist. Any colored mana costs must be paid by the spell’s controller, even if the assisting player paid mana of that color.")
        ruling("2018-06-08", "If an effect allows a player to cast a spell spending mana “as though it were mana of any color” or “of any type,” that player must still pay for the colored mana in that spell’s total cost. That cost doesn’t become generic.")
        ruling("2018-06-08", "Assist allows another player to pay for any amount of generic mana. If an effect changes the cost of the spell, the amount that player may pay will be more or less than the amount in the spell’s reminder text.")
        ruling("2018-06-08", "You may reveal a card with assist and discuss how to pay for it before you begin to cast the spell. Targets are chosen for that spell before you choose another player to help you pay for it and before that player has committed any mana to doing so.")
    }
}
