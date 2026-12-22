package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TriangleOfWar = card("Triangle of War") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, Sacrifice this artifact: Target creature you control fights target creature an opponent " +
        "controls. (Each deals damage equal to its power to the other.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.SacrificeSelf)
        val mine = target(TargetFilter.CreatureYouControl)
        val theirs = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.Fight(mine, theirs)
        description = "{2}, Sacrifice this artifact: Target creature you control fights target creature an opponent controls."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "158"
        artist = "Ian Miller"
        flavorText = "The Zhalfirin war triangle represents a trinity of might, faith, and guile."
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4c1d7d4d-bed7-4d28-a304-ad33f42e9831.jpg?1783946972"
        ruling("2004-10-04", "If either target is illegal when the ability resolves, it will do nothing.")
    }
}
