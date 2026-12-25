package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Highland Weald
 * Snow Land
 *
 * This land enters tapped.
 * {T}: Add {R} or {G}.
 */
val HighlandWeald = card("Highland Weald") {
    manaCost = ""
    colorIdentity = "RG"
    typeLine = "Snow Land"
    oracleText = "This land enters tapped.\n" +
        "{T}: Add {R} or {G}."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.RED)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.GREEN)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "147"
        artist = "John Avon"
        flavorText = "\"Our noble land, enslaved by Rime,\nIs it our fate to freeze through time?\nIf this be true, oh wicked crime.\"\n—*The Dynasty of Winter Kings*"
        imageUri = "https://cards.scryfall.io/normal/front/3/8/38bcd111-0830-4fc0-a113-37eb306fb1a0.jpg"
    }
}
