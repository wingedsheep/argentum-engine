package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Whetwheel
 * {4}
 * Artifact
 *
 * {X}{X}, {T}: Target player mills X cards.
 * Morph {3} (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time for its morph cost.)
 *
 * The doubled `{X}{X}` is only the mana string: the announced X is what the ability mills
 * ([DynamicAmounts.xValue]), so X = 2 costs four mana and mills two. Turned face up it is a
 * noncreature artifact, so summoning sickness no longer stops it paying {T}.
 */
val Whetwheel = card("Whetwheel") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{X}{X}, {T}: Target player mills X cards.\n" +
        "Morph {3} (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time for its morph cost.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}{X}"), Costs.Tap)
        val player = target(Targets.Player)
        effect = Patterns.Library.mill(DynamicAmounts.xValue(), player)
        description = "{X}{X}, {T}: Target player mills X cards."
    }

    morph = "{3}"

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "168"
        artist = "Cyril Van Der Haegen"
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dc6040b6-cf02-4f7e-a275-177c3a6415aa.jpg?1783943090"
    }
}
