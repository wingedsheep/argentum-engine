package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MoveType

/**
 * Brainbite — Alara Reborn #18
 * {2}{U}{B} · Sorcery
 *
 * Target opponent reveals their hand. You choose a card from it. That player discards that card.
 * Draw a card.
 *
 * Canonical printing: Alara Reborn, the card's first printing.
 *
 * Coercion's reveal-and-pick discard followed by a cantrip draw for the caster.
 */
val Brainbite = card("Brainbite") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Sorcery"
    oracleText = "Target opponent reveals their hand. You choose a card from it. That player discards that card.\n" +
        "Draw a card."

    spell {
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, opponent.asPlayer), revealed = true)
            val discarded = chooseExactly(1, hand, prompt = "Choose a card for that player to discard")
            move(discarded, CardDestination.ToZone(Zone.GRAVEYARD, opponent.asPlayer),
                moveType = MoveType.Discard)
            run(Effects.DrawCards(1))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "18"
        artist = "Mark Hyzer"
        flavorText = "An Esper mage will leave a hole in your memory with surgical precision. A Grixis mage sees no reason to be so kind."
        imageUri = "https://cards.scryfall.io/normal/front/9/2/925c08bd-120d-49a5-a258-bda3859c1d4c.jpg"
    }
}
