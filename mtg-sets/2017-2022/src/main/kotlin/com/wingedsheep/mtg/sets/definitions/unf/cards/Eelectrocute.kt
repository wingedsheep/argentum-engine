package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CastThisWayExile
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val Eelectrocute = card("Eelectrocute") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Eelectrocute deals 2 damage to any target.\n" +
        "You may cast this card from your graveyard as long as you've rolled a 6 this turn. If you cast it this way and it would be put into your graveyard, exile it instead."

    spell {
        val victim = target(Targets.Any)
        effect = Effects.DealDamage(2, victim)
    }

    staticAbility {
        ability = MayCastSelfFromZones(
            zones = listOf(Zone.GRAVEYARD),
            condition = Conditions.CompareAmounts(DynamicAmounts.diceRolledThisTurn(result = 6), ComparisonOperator.GTE, 1),
            exileCastThisWay = CastThisWayExile.INSTEAD_OF_GRAVEYARD
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "106"
        artist = "Dave Greco"
        flavorText = "The midway's games aren't so much rigged as they are insulated and grounded."
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b19d1e98-f667-4a3b-9e78-a416118aec52.jpg?1783920570"
        ruling("2022-10-07", "For the last ability, it doesn't matter how many pips the die you rolled a 6 on had, whether that was a six-sided die or a d20. As long as you rolled a 6 on any die that turn, you may cast Eelectrocute from your graveyard.")
        ruling("2022-10-07", "If you cast Eelectrocute from your graveyard, you still pay its costs.")
        ruling("2022-10-07", "If you cast Eelectrocute from your graveyard using another permission, you won't exile it instead (unless that permission also states that you exile it).")
    }
}
