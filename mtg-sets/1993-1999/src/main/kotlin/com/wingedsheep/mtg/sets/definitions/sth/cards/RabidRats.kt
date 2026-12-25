package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RabidRats = card("Rabid Rats") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Rat"
    power = 1
    toughness = 1
    oracleText = "{T}: Target blocking creature gets -1/-1 until end of turn."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature.blocking())
        effect = Effects.ModifyStats(-1, -1, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "67"
        artist = "Matthew D. Wilson"
        flavorText = "Every sentence in Volrath's prisons ends the same way."
        imageUri = "https://cards.scryfall.io/normal/front/e/d/ed8c028e-6656-47ef-97fb-de99f8833d5f.jpg?1783946560"
    }
}
