package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Frost Marsh
 * Snow Land
 *
 * This land enters tapped.
 * {T}: Add {U} or {B}.
 */
val FrostMarsh = card("Frost Marsh") {
    manaCost = ""
    colorIdentity = "UB"
    typeLine = "Snow Land"
    oracleText = "This land enters tapped.\n" +
        "{T}: Add {U} or {B}."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLUE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLACK)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "146"
        artist = "Jim Pavelec"
        flavorText = "\"Now caged in Winter's bitter chill,\nOur people cry, their voices shrill—\nEternal cold breaks down their will.\"\n—*The Dynasty of Winter Kings*"
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9320033-d8d7-4a01-80db-60de222040e6.jpg"
    }
}
