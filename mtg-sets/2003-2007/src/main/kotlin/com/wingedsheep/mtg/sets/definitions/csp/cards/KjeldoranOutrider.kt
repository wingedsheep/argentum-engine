package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Kjeldoran Outrider
 * {1}{W}
 * Creature — Human Soldier
 * 2/2
 *
 * {W}: This creature gets +0/+1 until end of turn.
 */
val KjeldoranOutrider = card("Kjeldoran Outrider") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    oracleText = "{W}: This creature gets +0/+1 until end of turn."
    power = 2
    toughness = 2

    activatedAbility {
        cost = Costs.Mana("{W}")
        effect = Effects.ModifyStats(0, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "12"
        artist = "Carl Critchlow"
        flavorText = "\"I listen to people. He sniffs the wind. And we both sense something big coming. Something very big.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd641b1d-dab8-415b-9655-09e033df761d.jpg"
    }
}
