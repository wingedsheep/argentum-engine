package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Pitchstone Wall — Torment #110
 * {2}{R} · Creature — Wall · 2/5
 *
 * Defender
 * Whenever you discard a card, you may sacrifice this creature. If you do, return the discarded card
 * from your graveyard to your hand.
 *
 * One trigger per discarded card, but only one can sacrifice this creature. A card that has left the
 * graveyard is a new object and isn't returned (CR 400.7). A card discarded with madness is returned if
 * it wasn't cast and is in the graveyard by then (CR 702.35c).
 */
val PitchstoneWall = card("Pitchstone Wall") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Wall"
    power = 2
    toughness = 5
    oracleText = "Defender (This creature can't attack.)\n" +
        "Whenever you discard a card, you may sacrifice this creature. If you do, return the discarded " +
        "card from your graveyard to your hand."

    keywords(Keyword.DEFENDER)

    triggeredAbility {
        trigger = Triggers.you.discards()
        effect = Effects.MayPay(
            cost = SacrificeSelfEffect,
            then = Effects.ReturnToHandFromGraveyard(EffectTarget.TriggeringEntity),
        )
        description = "Whenever you discard a card, you may sacrifice this creature. If you do, return the " +
            "discarded card from your graveyard to your hand."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "110"
        artist = "David Martin"
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9bfea263-6ff0-41be-9755-03bcdebfb255.jpg?1783945146"
    }
}
