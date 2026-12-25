package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Tresserhorn Sinks
 * Snow Land
 *
 * This land enters tapped.
 * {T}: Add {B} or {R}.
 */
val TresserhornSinks = card("Tresserhorn Sinks") {
    manaCost = ""
    colorIdentity = "BR"
    typeLine = "Snow Land"
    oracleText = "This land enters tapped.\n" +
        "{T}: Add {B} or {R}."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLACK)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.RED)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "150"
        artist = "Darrell Riche"
        flavorText = "\"Our land oppressed by silent Cold,\nWe weary wretches, young and old,\nPray that Springtime loose his hold.\"\n—*The Dynasty of Winter Kings*"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4bd8fe2c-2297-4e19-8a87-01eb99b8c6dc.jpg"
    }
}
