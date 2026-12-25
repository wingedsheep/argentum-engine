package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Cabal Surgeon — Torment #52
 * {2}{B}{B} · Creature — Human Minion · 2/1
 *
 * {2}{B}{B}, {T}, Exile two cards from your graveyard: Return target creature card from your
 * graveyard to your hand.
 */
val CabalSurgeon = card("Cabal Surgeon") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Minion"
    power = 2
    toughness = 1
    oracleText = "{2}{B}{B}, {T}, Exile two cards from your graveyard: Return target creature card from your graveyard to your hand."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}{B}{B}"),
            Costs.Tap,
            Costs.ExileFromGraveyard(2)
        )
        val creatureCard = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.ReturnToHand(creatureCard)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "52"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/2/9/29ce55a2-d838-48ab-862e-d419b0cda3c9.jpg?1783945159"
    }
}
