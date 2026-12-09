package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Flickerwisp
 * {1}{W}{W}
 * Creature — Elemental
 * 3/1
 *
 * Flying
 * When this creature enters, exile another target permanent. Return that card to the
 * battlefield under its owner's control at the beginning of the next end step.
 *
 * The Glimmerpoint Stag blink: [Effects.Exile] then a step-based delayed [Step.END] trigger. A
 * step-based delayed trigger fires only when an end step *begins*, so one created during an end
 * step waits for the next turn's end step — the card's classic end-step blink.
 */
val Flickerwisp = card("Flickerwisp") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Elemental"
    power = 3
    toughness = 1
    oracleText = "Flying\n" +
        "When this creature enters, exile another target permanent. Return that card to the " +
        "battlefield under its owner's control at the beginning of the next end step."

    keywords(Keyword.FLYING)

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
        collectorNumber = "6"
        artist = "Jeremy Enecio"
        flavorText = "Its wings disturb more than air."
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5bb3cb5c-8d66-4f5e-a9a9-917e6045f024.jpg?1783942694"
        ruling("2021-03-19", "The exiled card will return to the battlefield at the beginning of the end step even if Flickerwisp is no longer on the battlefield.")
        ruling("2021-03-19", "If the permanent that returns to the battlefield has any abilities that trigger at the beginning of the end step, those abilities won't trigger that turn.")
        ruling("2021-03-19", "Auras attached to the exiled permanent will be put into their owners' graveyards. Equipment attached to the exiled permanent will become unattached and remain on the battlefield. Any counters on the exiled permanent will cease to exist. Once the exiled permanent returns, it's considered a new object with no relation to the object that it was.")
        ruling("2021-03-19", "If a token is exiled this way, it will cease to exist and won't return to the battlefield.")
    }
}
