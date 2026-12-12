package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Zoetic Cavern
 * Land
 *
 * {T}: Add {C}.
 * Morph {2} (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time for its morph cost.)
 *
 * Casting it face down is casting a creature spell, not playing a land, so it doesn't use the turn's
 * land play. Face down it has no mana ability.
 */
val ZoeticCavern = card("Zoetic Cavern") {
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "Morph {2} (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time for its morph cost.)"

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
    }

    morph = "{2}"

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "180"
        artist = "Lars Grant-West"
        flavorText = "Nothing lives within it, yet there is life."
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c1db30e1-31df-44b9-930a-02428bd5ce47.jpg"
    }
}
