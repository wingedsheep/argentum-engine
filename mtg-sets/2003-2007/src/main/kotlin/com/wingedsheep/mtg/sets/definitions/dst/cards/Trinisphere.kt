package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostGating
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val Trinisphere = card("Trinisphere") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "As long as this artifact is untapped, each spell that would cost less than three mana to cast " +
        "costs three mana to cast. (Additional mana in the cost may be paid with any color of mana or " +
        "colorless mana. For example, a spell that would cost {1}{B} to cast costs {2}{B} to cast instead.)"

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.AnyCaster(GameObjectFilter.Any),
            modification = CostModification.MinimumMana(3),
            gating = CostGating.OnlyIf(Conditions.SourceIsUntapped)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "154"
        artist = "Tim Hildebrandt"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d465597a-362e-4bd0-b547-f11d8807e597.jpg?1783944416"
        ruling("2020-08-07", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying, add any cost increases, then apply any cost reductions. Finally, apply Trinisphere's effect if the mana component of the spell's cost is less than three mana. The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
        ruling("2020-08-07", "If Trinisphere leaves the battlefield or becomes tapped or untapped as a cost to cast a spell, this cost is paid after you've locked in the total cost.")
    }
}
