package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Glimmerpoint Stag
 * {2}{W}{W}
 * Creature — Elk
 * 3/3
 *
 * Vigilance
 * When this creature enters, exile another target permanent. Return that card to the
 * battlefield under its owner's control at the beginning of the next end step.
 *
 * The Galepowder Mage blink on an enters trigger and widened to any other permanent: an
 * [Effects.Exile] followed by a delayed [Step.END] trigger that moves the card back. Returning
 * to [Zone.BATTLEFIELD] puts it under its owner's control, so a stolen permanent goes home.
 */
val GlimmerpointStag = card("Glimmerpoint Stag") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Elk"
    power = 3
    toughness = 3
    oracleText = "Vigilance\n" +
        "When this creature enters, exile another target permanent. Return that card to the " +
        "battlefield under its owner's control at the beginning of the next end step."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val permanent = target(TargetFilter.Permanent.other())
        effect = Effects.Exile(permanent) then
            Effects.CreateDelayedTrigger(
                step = Step.END,
                effect = Effects.Move(permanent, Zone.BATTLEFIELD)
            )
        description = "exile another target permanent. Return that card to the battlefield " +
            "under its owner's control at the beginning of the next end step."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "9"
        artist = "Ryan Pancoast"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5fb553f3-b1f6-47e7-94c1-8c09410c7163.jpg"
    }
}
