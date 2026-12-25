package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DyfedTheGuidingHand = card("Dyfed, the Guiding Hand") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Planeswalker — Dyfed"
    oracleText = "+1: Create two tapped Powerstone tokens. (They're artifacts with \"{T}: Add {C}. This mana can't " +
        "be spent to cast a nonartifact spell.\")\n" +
        "−X: Untap X target artifacts.\n" +
        "−6: Search your library for an artifact card, put it onto the battlefield, then shuffle.\n" +
        "Dyfed, the Guiding Hand can be your commander."

    startingLoyalty = 4

    loyaltyAbility(1) {
        effect = Effects.CreatePowerstone(2, tapped = true)
    }

    loyaltyAbilityX {
        targets(TargetFilter.Artifact, exactly = DynamicAmounts.xValue())
        effect = Effects.ForEachTarget(Effects.Untap(EffectTarget.ContextTarget(0)))
    }

    loyaltyAbility(-6) {
        effect = Patterns.Library.searchLibrary(GameObjectFilter.Artifact, destination = SearchDestination.BATTLEFIELD)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Alix Branwyn"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/067f5bb8-eff0-4b6f-8b2a-77c902f6584e.jpg?1796744248"
    }
}
