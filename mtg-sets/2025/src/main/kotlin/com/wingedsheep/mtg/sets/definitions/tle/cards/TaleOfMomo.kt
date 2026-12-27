package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostGating
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val TaleOfMomo = card("Tale of Momo") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "This spell costs {2} less to cast if a creature left the battlefield under your control this turn.\n" +
        "Search your library and/or graveyard for an Ally creature card, reveal it, and put it into your " +
        "hand. If you search your library this way, shuffle."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGeneric(2),
            gating = CostGating.OnlyIf(Conditions.CompareAmounts(DynamicAmounts.creaturesLeftBattlefieldThisTurn(), ComparisonOperator.GT, 0))
        )
    }

    spell {
        effect = Patterns.Library.searchLibraryAndOrGraveyard(
            filter = GameObjectFilter.Creature.withSubtype("Ally"),
            reveal = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "86"
        artist = "Tetsuko"
        flavorText = "Rain filled Appa's pawprint, and despair filled Momo's heart."
        imageUri = "https://cards.scryfall.io/normal/front/3/3/334d02cb-3a9c-4f1b-b6da-5ac4b1bef471.jpg?1783904833"
        ruling("2025-10-02", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying, add any cost increases, then apply any cost reductions (such as that of Tale of Momo's first ability). The mana value of the spell is determined by only its mana cost, no matter what the total cost to cast that spell was.")
    }
}
