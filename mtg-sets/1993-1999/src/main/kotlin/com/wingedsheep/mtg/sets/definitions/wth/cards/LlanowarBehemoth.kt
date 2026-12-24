package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LlanowarBehemoth = card("Llanowar Behemoth") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental"
    power = 4
    toughness = 4
    oracleText = "Tap an untapped creature you control: This creature gets +1/+1 until end of turn."

    activatedAbility {
        cost = Costs.TapPermanents(1)
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "132"
        artist = "Hannibal King"
        flavorText = "\"Most people can't build decent weapons out of stone or steel. Trust the elves to do it with only mud and vines.\"\n—Gerrard of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3d5d9bd0-7ce9-4a1e-a8b2-5c1dbb014917.jpg?1783946719"
        ruling("2008-04-01", "Since the activated ability doesn't have a tap symbol in its cost, you can tap a creature (including Llanowar Behemoth itself) that hasn't been under your control since your most recent turn began to pay the cost.")
    }
}
