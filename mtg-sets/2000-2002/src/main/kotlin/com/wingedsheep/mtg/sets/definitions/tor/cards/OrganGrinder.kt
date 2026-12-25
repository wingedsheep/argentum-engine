package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Organ Grinder — Torment #75
 * {2}{B} · Creature — Zombie · 3/1
 *
 * {T}, Exile three cards from your graveyard: Target player loses 3 life.
 */
val OrganGrinder = card("Organ Grinder") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 3
    toughness = 1
    oracleText = "{T}, Exile three cards from your graveyard: Target player loses 3 life."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.ExileFromGraveyard(3))
        val player = target(Targets.Player)
        effect = Effects.LoseLife(3, player)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "75"
        artist = "Adam Rex"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/6233d4c3-9407-41b0-92a9-5f90dfd6a584.jpg?1783945154"
    }
}
