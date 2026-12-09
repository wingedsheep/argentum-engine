package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Wilderness Hypnotist
 * {2}{U}{U}
 * Creature — Merfolk Wizard
 * 1/3
 * {T}: Target red or green creature gets -2/-0 until end of turn.
 */
val WildernessHypnotist = card("Wilderness Hypnotist") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Wizard"
    power = 1
    toughness = 3
    oracleText = "{T}: Target red or green creature gets -2/-0 until end of turn."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature.withAnyColor(Color.RED, Color.GREEN))
        effect = Effects.ModifyStats(-2, 0, t)
        description = "{T}: Target red or green creature gets -2/-0 until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "32"
        artist = "Rebecca Guay"
        flavorText = "\"I felt as if I were moving in brackish water, as if I were drowning, even though I knew I stood on dry land.\"\n—Dindun of Kulrath Mine"
        imageUri = "https://cards.scryfall.io/normal/front/1/9/1947000d-bc0f-4f8b-a9a6-09bf29f846ea.jpg?1783942688"
    }
}
