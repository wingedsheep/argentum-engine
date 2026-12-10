package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Turn to Mist
 * {1}{W/U}
 * Instant
 * Exile target creature. Return that card to the battlefield under its owner's control at the
 * beginning of the next end step.
 *
 * Otherworldly Journey's blink shape without the counter: exile, then a delayed end-step `Move`
 * of the same card. "Under its owner's control" is the battlefield move's default for a returning
 * card; an exiled token ceases to exist and never comes back.
 */
val TurnToMist = card("Turn to Mist") {
    manaCost = "{1}{W/U}"
    colorIdentity = "WU"
    typeLine = "Instant"
    oracleText = "Exile target creature. Return that card to the battlefield under its owner's control " +
        "at the beginning of the next end step."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.Exile(creature) then
            Effects.CreateDelayedTrigger(
                step = Step.END,
                effect = Effects.Move(creature, Zone.BATTLEFIELD)
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "155"
        artist = "Greg Staples"
        flavorText = "\"Did you expect me to dodge? How quaint.\"\n—Olka, mistmeadow witch"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/75a62b31-986c-4722-97da-d984272f0f05.jpg?1783942734"
        ruling("2018-12-07", "If a token is exiled this way, it will cease to exist and won't return to the battlefield.")
        ruling("2018-12-07", "Once the exiled creature returns, it's considered a new object with no relation to the object that it was. Auras attached to the exiled creature will be put into their owners' graveyards. Equipment attached to the exiled creature will become unattached and remain on the battlefield. Any counters on the exiled creature will cease to exist.")
    }
}
