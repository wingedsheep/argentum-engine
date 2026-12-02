package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.PermanentsEnterTapped
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Due Respect — New Phyrexia #8
 * {1}{W} · Instant
 *
 * Permanents enter tapped this turn.
 * Draw a card.
 *
 * The enters-tapped clause is a floating replacement granted until end of turn (the Nahiri's
 * Lithoforming shape) with the default `PermanentsEnterTapped` filter — any permanent entering
 * under any player's control, played, cast, or put onto the battlefield.
 */
val DueRespect = card("Due Respect") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Permanents enter tapped this turn.\nDraw a card."

    spell {
        effect = Effects.GrantReplacementEffect(
            replacement = PermanentsEnterTapped(),
            target = EffectTarget.Self,
            duration = Duration.EndOfTurn
        ) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "8"
        artist = "James Ryman"
        flavorText = "\"A display of humility is required of those who still possess such frailties.\"\n—Elesh Norn, Grand Cenobite"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a7159850-964b-4f12-957f-614eb0570544.jpg?1783941328"
    }
}
