package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GalecasterColossus = card("Galecaster Colossus") {
    manaCost = "{5}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Giant Wizard"
    power = 5
    toughness = 6
    oracleText = "Tap an untapped Wizard you control: Return target nonland permanent you don't control to its " +
        "owner's hand."

    activatedAbility {
        cost = Costs.TapPermanents(1, GameObjectFilter.Permanent.withSubtype(Subtype.WIZARD))
        val t = target(TargetFilter(GameObjectFilter.NonlandPermanent.youDontControl()))
        effect = Effects.ReturnToHand(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Darek Zabrocki"
        flavorText = "Ground bones, broken glass, and splintered shipwrecks make up the sands of his shores."
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e57f6be-44d0-4823-a130-b79dbd025994.jpg?1783935950"
        ruling("2017-08-25", "To activate Galecaster Colossus’s ability, you may tap any untapped Wizard you control, including one you haven’t controlled continuously since the beginning of your most recent turn, such as itself. (Note that tapping the creature doesn’t use {T} [the tap symbol].)")
    }
}
