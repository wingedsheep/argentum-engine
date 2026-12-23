package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CurtainsCall = card("Curtains' Call") {
    manaCost = "{5}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Undaunted (This spell costs {1} less to cast for each opponent.)\n" +
        "Destroy two target creatures."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.Dynamic(DynamicAmounts.playerCount()),
            ),
        )
    }

    spell {
        targets(TargetFilter.Creature, count = 2)
        effect = Effects.ForEachTarget(Effects.Destroy(EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "James Ryman"
        flavorText = "\"We give the audience what they want.\"\n—Juri, proprietor of the Juri Revue"
        imageUri = "https://cards.scryfall.io/normal/front/d/d/dd71fd53-5c84-4d08-a7f5-16657413ac4c.jpg?1783937089"
        ruling("2016-11-08", "You can't cast Curtains' Call without two creatures to target. If one becomes an illegal target after you've cast Curtains' Call, the other will still be destroyed.")
        ruling("2016-11-08", "Causing an opponent to lose the game after you've announced that you're casting a spell with undaunted and determined its total cost won't cause you to have to pay more mana.")
        ruling("2016-11-08", "Effects that reduce what you pay to cast a spell don't affect its mana value.")
    }
}
