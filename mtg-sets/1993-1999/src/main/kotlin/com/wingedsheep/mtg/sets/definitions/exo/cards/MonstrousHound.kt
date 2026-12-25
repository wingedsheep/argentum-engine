package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.CantBlockUnless
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val MonstrousHound = card("Monstrous Hound") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dog"
    power = 4
    toughness = 4
    oracleText = "This creature can't attack unless you control more lands than defending player.\n" +
        "This creature can't block unless you control more lands than attacking player."

    staticAbility {
        ability = CantAttackUnless(
            Conditions.CompareAmounts(
                DynamicAmounts.count(Player.You, Zone.BATTLEFIELD, GameObjectFilter.Land),
                ComparisonOperator.GT,
                DynamicAmounts.count(Player.DefendingPlayer, Zone.BATTLEFIELD, GameObjectFilter.Land)
            )
        )
    }

    staticAbility {
        ability = CantBlockUnless(
            Conditions.CompareAmounts(
                DynamicAmounts.count(Player.You, Zone.BATTLEFIELD, GameObjectFilter.Land),
                ComparisonOperator.GT,
                DynamicAmounts.count(Player.ActivePlayer, Zone.BATTLEFIELD, GameObjectFilter.Land)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "89"
        artist = "Dermot Power"
        flavorText = "\"Stay.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5066b1b-3910-4434-83d6-030851f20bcf.jpg?1783946510"
    }
}
