package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostGating
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val AvatarOfWill = card("Avatar of Will") {
    manaCost = "{6}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Avatar"
    power = 5
    toughness = 6
    oracleText = "If an opponent has no cards in hand, this spell costs {6} less to cast.\n" +
        "Flying"

    keywords(Keyword.FLYING)

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGeneric(6),
            gating = CostGating.OnlyIf(Conditions.CompareAmounts(
                DynamicAmounts.leastAmongPlayers(DynamicAmounts.cardsInYourHand(), Player.EachOpponent),
                ComparisonOperator.LTE, 0
            ))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "rk post"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf65efc7-6ab5-4116-b003-1f028af80939.jpg?1783945792"
        ruling("2004-10-04", "The mana value of this card is still 8, even if you only pay {U}{U} to cast it.")
    }
}
