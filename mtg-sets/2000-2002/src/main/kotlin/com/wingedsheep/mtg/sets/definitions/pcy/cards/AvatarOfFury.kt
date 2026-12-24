package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostGating
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AvatarOfFury = card("Avatar of Fury") {
    manaCost = "{6}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Avatar"
    power = 6
    toughness = 6
    oracleText = "If an opponent controls seven or more lands, this spell costs {6} less to cast.\n" +
        "Flying\n" +
        "{R}: This creature gets +1/+0 until end of turn."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGeneric(6),
            gating = CostGating.OnlyIf(Conditions.CompareAmounts(
                DynamicAmounts.greatestControlledBySinglePlayer(GameObjectFilter.Land, Player.EachOpponent), ComparisonOperator.GTE, 7
            ))
        )
    }

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "82"
        artist = "rk post"
        imageUri = "https://cards.scryfall.io/normal/front/5/2/528293b4-ce3b-4623-8ced-496701d7265b.jpg?1783945780"
        ruling("2004-10-04", "The mana value of this card is still 8, even if you only pay {R}{R} to cast it.")
    }
}
