package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostGating
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Avatar of Might (Prophecy #109)
 * {6}{G}{G}
 * Creature — Avatar
 * 8/8
 *
 * If an opponent controls at least four more creatures than you, this spell costs {6} less to cast.
 * Trample
 *
 * "An opponent" is any single opponent, not their combined total: the condition compares the
 * greatest creature count among opponents against the caster's count plus four.
 */
val AvatarOfMight = card("Avatar of Might") {
    manaCost = "{6}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Avatar"
    power = 8
    toughness = 8
    oracleText = "If an opponent controls at least four more creatures than you, this spell costs {6} less " +
        "to cast.\nTrample (This creature can deal excess combat damage to the player or planeswalker " +
        "it's attacking.)"

    keywords(Keyword.TRAMPLE)

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGeneric(6),
            gating = CostGating.OnlyIf(
                Conditions.CompareAmounts(
                    DynamicAmounts.greatestControlledBySinglePlayer(
                        GameObjectFilter.Creature,
                        Player.EachOpponent,
                    ),
                    ComparisonOperator.GTE,
                    DynamicAmounts.creaturesYouControl() + 4,
                )
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "109"
        artist = "rk post"
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c97614db-167e-4ede-96bd-77ed90b57d4e.jpg"
        ruling("2004-10-04", "The mana value of this card is still 8, even if you only pay {G}{G} to cast it.")
    }
}
