package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DwarvenBloodboiler = card("Dwarven Bloodboiler") {
    manaCost = "{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dwarf"
    power = 2
    toughness = 2
    oracleText = "Tap an untapped Dwarf you control: Target creature gets +2/+0 until end of turn."

    activatedAbility {
        cost = Costs.TapPermanents(1, GameObjectFilter.Permanent.withSubtype("Dwarf"))
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(2, 0, creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "84"
        artist = "Arnie Swekel"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9ac576b2-cda4-4aea-aa5c-933ec0457dda.jpg"
        ruling("2004-10-04", "You may tap Dwarven Bloodboiler itself, even on the turn it enters. The cost does not use the tap symbol.")
    }
}
