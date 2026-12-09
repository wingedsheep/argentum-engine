package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Kiss of the Amesha
 * {4}{W}{U}
 * Sorcery
 * Target player gains 7 life and draws two cards.
 */
val KissOfTheAmesha = card("Kiss of the Amesha") {
    manaCost = "{4}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Sorcery"
    oracleText = "Target player gains 7 life and draws two cards."

    spell {
        val player = target(Targets.Player)
        effect = Effects.GainLife(7, player) then Effects.DrawCards(2, player)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "177"
        artist = "Todd Lockwood"
        flavorText = "Once a year, Akrasa holds a joust that draws knights and their leotaus from every nation on Bant. The prize is an Akrasan sigil, but the true reward is the angel's kiss."
        imageUri = "https://cards.scryfall.io/normal/front/9/9/993b094f-1d43-4240-9333-398464fc1ac6.jpg?1783942543"
    }
}
