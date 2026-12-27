package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ThePyramidOfMars = card("The Pyramid of Mars") {
    colorIdentity = ""
    typeLine = "Plane — Mars"
    oracleText = "When you planeswalk to The Pyramid of Mars and at the beginning of your upkeep, surveil 2. (Look at the top two cards of your library, then put any number of them into your graveyard and the rest on top of your library in any order.)\nWhenever chaos ensues, return target creature card from your graveyard to the battlefield."

    triggeredAbility {
        trigger = Triggers.or(VariantTriggers.planeswalkTo(), Triggers.you.beginningOf(Step.UPKEEP))
        effect = Effects.Surveil(2)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.PutOntoBattlefieldFromGraveyard(target(TargetFilter.CreatureInYourGraveyard))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "597"
        artist = "Andreas Rocha"
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8aec22c6-4986-45aa-9b6b-8517bbbaed4e.jpg?1783914451"
    }
}
