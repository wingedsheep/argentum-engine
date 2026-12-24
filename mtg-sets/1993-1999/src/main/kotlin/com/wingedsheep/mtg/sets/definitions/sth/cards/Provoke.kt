package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Provoke = card("Provoke") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Untap target creature you don't control. That creature blocks this turn if able.\n" +
        "Draw a card."

    spell {
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.Untap(t) then
            Effects.MarkMustBlockThisTurn(t) then
            Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "113"
        artist = "Terese Nielsen"
        flavorText = "Mirri did not have time to think, only to react."
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fa3c58f1-5276-420e-8c09-d256492ee87b.jpg?1783946548"
        ruling("2004-10-04", "You can target an untapped creature.")
    }
}
