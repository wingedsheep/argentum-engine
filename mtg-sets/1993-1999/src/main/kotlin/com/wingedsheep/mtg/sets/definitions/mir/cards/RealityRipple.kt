package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RealityRipple = card("Reality Ripple") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target artifact, creature, or land phases out. (While it's phased out, it's treated as though it " +
        "doesn't exist. It phases in before its controller untaps during their next untap step.)"

    spell {
        val permanent = target(TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Creature or GameObjectFilter.Land))
        effect = Effects.PhaseOut(permanent)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "87"
        artist = "Alan Rabinowitz"
        flavorText = "\"Can you prepare for the unexpected? No, you cannot. You can prepare only to be surprised.\"\n—Teferi"
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c5b94eed-2a45-4a6b-a06b-a2021b174bc5.jpg?1783947104"
    }
}
