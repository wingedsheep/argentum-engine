package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Razor Hippogriff — Scars of Mirrodin #17
 * {3}{W}{W} · Creature — Hippogriff 3/3
 *
 * Flying
 * When this creature enters, return target artifact card from your graveyard to your hand. You
 * gain life equal to that card's mana value.
 *
 * The life gain reads the returned card's mana value off the target (now in hand) on resolution.
 */
val RazorHippogriff = card("Razor Hippogriff") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Hippogriff"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "When this creature enters, return target artifact card from your graveyard to your hand. " +
        "You gain life equal to that card's mana value."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.ArtifactInYourGraveyard)
        effect = Effects.ReturnToHand(t) then Effects.GainLife(DynamicAmounts.targetManaValue())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "17"
        artist = "David Rapoza"
        flavorText = "She incubates her eggs in gold and mana."
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fc7ac3bf-eed2-417d-8b60-e8c84bfb98ab.jpg?1783941743"
    }
}
