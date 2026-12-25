package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Arctic Flats
 * Snow Land
 *
 * This land enters tapped.
 * {T}: Add {G} or {W}.
 */
val ArcticFlats = card("Arctic Flats") {
    manaCost = ""
    colorIdentity = "WG"
    typeLine = "Snow Land"
    oracleText = "This land enters tapped.\n" +
        "{T}: Add {G} or {W}."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.GREEN)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.WHITE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "143"
        artist = "John Avon"
        flavorText = "\"A realm once green now ruled by Frost,\nWhere flesh and field both pay its cost.\nThose dearly loved, forever lost . . .\"\n—*The Dynasty of Winter Kings*"
        imageUri = "https://cards.scryfall.io/normal/front/6/0/609b15f6-e65b-46d6-95e8-dc39f25d7efa.jpg"
    }
}
