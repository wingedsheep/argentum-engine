package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val JovensTools = card("Joven's Tools") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{4}, {T}: Target creature can't be blocked this turn except by Walls."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        effect = Effects.GrantCantBeBlockedExceptBy(creature, GameObjectFilter.Creature.withSubtype(Subtype.WALL))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "108"
        artist = "Nicola Leonard"
        flavorText = "\"If that thief Joven ever shows his head around here again, make sure he leaves without it.\"\n—Eron the Relentless"
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d2520b38-76c1-45a2-9cda-a305f70762bd.jpg?1783947273"
    }
}
