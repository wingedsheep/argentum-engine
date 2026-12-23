package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CrownOfTheAges = card("Crown of the Ages") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{4}, {T}: Attach target Aura attached to a creature to another creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        val aura = target(
            TargetFilter(GameObjectFilter.Enchantment.withSubtype("Aura").attachedTo(GameObjectFilter.Creature))
        )
        effect = Effects.AttachToChosenHost(aura, GameObjectFilter.Creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "315"
        artist = "Dan Frazier"
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fce2991f-48e1-4cfe-af0a-18b6d9400493.jpg?1783947460"
        ruling("2004-10-04", "This only targets the Aura and not either creature. This means it can move Auras onto a creature which can’t normally be targeted by spells and abilities if the Aura is legal on that creature.")
    }
}
