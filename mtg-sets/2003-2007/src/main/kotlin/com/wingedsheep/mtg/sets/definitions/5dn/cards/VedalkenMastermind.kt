package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Vedalken Mastermind — Fifth Dawn #40
 * {U}{U} · Creature — Vedalken Wizard · 1/2
 *
 * {U}, {T}: Return target permanent you control to its owner's hand.
 *
 * Tolarian Sentinel's bounce without the discard: [Effects.ReturnToHand] over
 * [TargetFilter.PermanentYouControl] — a way to save a permanent from removal or reuse an
 * enters-the-battlefield trigger.
 */
val VedalkenMastermind = card("Vedalken Mastermind") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Vedalken Wizard"
    power = 1
    toughness = 2
    oracleText = "{U}, {T}: Return target permanent you control to its owner's hand."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        val permanent = target(TargetFilter.PermanentYouControl)
        effect = Effects.ReturnToHand(permanent)
        description = "{U}, {T}: Return target permanent you control to its owner's hand."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "40"
        artist = "Darrell Riche"
        flavorText = "The vedalken see other beings from a cold distance, as either experimental subjects or objects of study."
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c4d8c7ed-62ce-4865-8f9e-5fcc8b23cff5.jpg?1783944402"
    }
}
