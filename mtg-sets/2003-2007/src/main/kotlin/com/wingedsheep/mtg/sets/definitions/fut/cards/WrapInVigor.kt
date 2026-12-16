package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Wrap in Vigor
 * {1}{G}
 * Instant
 * Regenerate each creature you control.
 *
 * The Golgari Charm / Loxodon Hierarch shape: [Effects.ForEachInGroup] over the creatures you
 * control at resolution, giving each its own regeneration shield.
 */
val WrapInVigor = card("Wrap in Vigor") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Regenerate each creature you control."

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreaturesYouControl,
            Effects.Regenerate(EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "141"
        artist = "John Donahue"
        flavorText = "Some nature mages unknowingly took advantage of the temporal energies still swirling on " +
            "Dominaria. What they mistook for healing magic was in fact the manipulation of time."
        imageUri = "https://cards.scryfall.io/normal/front/0/7/070d438a-ce68-480b-bdfc-1fc3e151e5f8.jpg?1783943096"
        ruling(
            "2007-05-01",
            "Wrap in Vigor sets up a separate regeneration shield on each creature you control at the time it resolves."
        )
    }
}
