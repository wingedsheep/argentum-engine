package com.wingedsheep.mtg.sets.definitions.ogw.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

val Wastes = card("Wastes") {
    colorIdentity = ""
    typeLine = "Basic Land"
    oracleText = "{T}: Add {C}."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "183"
        artist = "Jason Felix"
        imageUri = "https://cards.scryfall.io/normal/front/7/0/7019912c-bd9b-4b96-9388-400794909aa1.jpg?1783937889"
        ruling("2021-03-19", "Wastes is not a land type. If something asks you to name a land type, you can't choose Wastes.")
        ruling("2021-03-19", "In Limited events (including Sealed Deck and Booster Draft), Wastes must be in your card pool to be included in your deck. You can't add Wastes to your card pool in the same way that you can add other basic lands.")
        ruling("2021-03-19", "Because Wastes is a basic land, you can include as many of them as you like in your Constructed decks.")
    }
}
