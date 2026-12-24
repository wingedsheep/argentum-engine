package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MischievousPoltergeist = card("Mischievous Poltergeist") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "Pay 1 life: Regenerate this creature."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.PayLife(1)
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "74"
        artist = "DiTerlizzi"
        flavorText = "\"The past is a ghost that haunts you from the moment it exists until the moment you don't.\"\n—Gerrard of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/054254ee-29cf-48d7-afbf-cb6de83e513e.jpg?1783946733"
    }
}
