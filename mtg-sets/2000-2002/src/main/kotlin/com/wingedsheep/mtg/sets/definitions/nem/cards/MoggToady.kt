package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.CantBlockUnless
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val MoggToady = card("Mogg Toady") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 2
    toughness = 2
    oracleText = "This creature can't attack unless you control more creatures than defending player.\n" +
        "This creature can't block unless you control more creatures than attacking player."

    staticAbility {
        ability = CantAttackUnless(
            Conditions.CompareAmounts(
                DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).count(),
                ComparisonOperator.GT,
                DynamicAmounts.battlefield(Player.DefendingPlayer, GameObjectFilter.Creature).count()
            )
        )
    }

    staticAbility {
        ability = CantBlockUnless(
            Conditions.CompareAmounts(
                DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).count(),
                ComparisonOperator.GT,
                DynamicAmounts.battlefield(Player.ControllerOfIterationEntity, GameObjectFilter.Creature).count()
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "95"
        artist = "Mike Ploog"
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee8edaf6-d46e-4efb-8bc0-ec11e06eb499.jpg?1783945817"
    }
}
