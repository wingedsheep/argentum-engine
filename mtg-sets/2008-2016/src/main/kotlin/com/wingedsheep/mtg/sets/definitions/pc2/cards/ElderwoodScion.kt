package com.wingedsheep.mtg.sets.definitions.pc2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val ElderwoodScion = card("Elderwood Scion") {
    manaCost = "{3}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Creature — Elemental"
    power = 4
    toughness = 4
    oracleText = "Trample, lifelink\n" +
        "Spells you cast that target this creature cost {2} less to cast.\n" +
        "Spells your opponents cast that target this creature cost {2} more to cast."

    keywords(Keyword.TRAMPLE, Keyword.LIFELINK)

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any),
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.FixedIfAnyTargetMatches(2, GameObjectFilter.Any.withStatePredicate(StatePredicate.IsSource))
            )
        )
    }

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.OpponentsCastTargeting(GroupFilter.source()),
            modification = CostModification.IncreaseGeneric(2)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "88"
        artist = "Nils Hamm"
        flavorText = "The Sunbriar druids believe that every life begins in its heart and ends under its hooves."
        imageUri = "https://cards.scryfall.io/normal/front/e/a/ea8855fe-6734-462f-8786-0bde324409d0.jpg?1783940602"
        ruling("2012-06-01", "Aura spells require a target when they are cast. Elderwood Scion’s cost-reduction ability will affect Aura spells cast targeting it.")
        ruling("2012-06-01", "Elderwood Scion’s cost-reduction ability can’t reduce the colored mana requirement of a spell.")
        ruling("2012-06-01", "Elderwood Scion’s cost-reduction ability can apply to any cost of a spell, including additional or alternative costs.")
        ruling("2012-06-01", "None of Elderwood Scion’s abilities affect abilities that target it.")
        ruling("2012-06-01", "Spells you cast that target Elderwood Scion will cost {2} less to cast even if those spells have additional targets. The same is true for spells your opponents cast costing {2} more.")
    }
}
