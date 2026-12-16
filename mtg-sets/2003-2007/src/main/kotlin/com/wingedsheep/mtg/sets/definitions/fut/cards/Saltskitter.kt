package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Saltskitter
 * {3}{W}
 * Creature — Wurm
 * 3/4
 * Whenever another creature enters, exile this creature. Return this creature to the battlefield
 * under its owner's control at the beginning of the next end step.
 *
 * "Another creature", with no "you control" — any player's creature triggers it (Essence Warden's
 * trigger). The effect is [Patterns.Exile.exileUntilEndStep] on [EffectTarget.Self], Hikari,
 * Twilight Guardian's self-flicker without the "may". The source reference carries its identity:
 * if Saltskitter left the battlefield (or was blinked into a new object) before the trigger
 * resolves, nothing is exiled and the delayed trigger returns nothing (CR 400.7).
 */
val Saltskitter = card("Saltskitter") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Wurm"
    power = 3
    toughness = 4
    oracleText = "Whenever another creature enters, exile this creature. Return this creature to the " +
        "battlefield under its owner's control at the beginning of the next end step."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).enters()
        effect = Patterns.Exile.exileUntilEndStep(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "14"
        artist = "Chippy"
        imageUri = "https://cards.scryfall.io/normal/front/8/2/823bdf79-998f-4d7c-834d-7a474cfa895e.jpg?1783943127"
        ruling(
            "2007-05-01",
            "If a creature enters after \"at the beginning of the end step\" abilities have triggered during " +
                "that turn, Saltskitter won't return to the battlefield until the end of the following turn."
        )
    }
}
