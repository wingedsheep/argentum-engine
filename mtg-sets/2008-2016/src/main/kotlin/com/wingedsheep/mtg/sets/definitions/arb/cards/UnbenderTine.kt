package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Unbender Tine
 * {2}{W}{U}
 * Artifact
 * {T}: Untap another target permanent.
 */
val UnbenderTine = card("Unbender Tine") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Artifact"
    oracleText = "{T}: Untap another target permanent."

    activatedAbility {
        cost = Costs.Tap
        val permanent = target(TargetFilter.Permanent.other())
        effect = Effects.Untap(permanent)
        description = "{T}: Untap another target permanent."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "15"
        artist = "Greg Hildebrandt"
        flavorText = "Creations made in madness may contain great power. The path to that power is as labyrinthine as the creator's mind."
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6ac7672c-c75f-4ce4-8f28-2c5db623e752.jpg"
    }
}
