package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Petravark — Torment #109
 * {3}{R} · Creature — Nightmare Beast · 2/2
 *
 * When this creature enters, exile target land.
 * When this creature leaves the battlefield, return the exiled card to the battlefield under its
 * owner's control.
 *
 * Two separate linked triggers (CR 607.2a), as on [FacelessButcher]: if Petravark leaves before the
 * first resolves, the second finds nothing and the land is exiled for good. The exile is mandatory,
 * so if the only lands in play are yours, you must target one of them.
 */
val Petravark = card("Petravark") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Nightmare Beast"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, exile target land.\n" +
        "When this creature leaves the battlefield, return the exiled card to the battlefield under its " +
        "owner's control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val land = target(TargetFilter.Land)
        effect = Effects.ExileLinkedToSource(land)
        description = "When this creature enters, exile target land."
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ReturnLinkedExileUnderOwnersControl()
        description = "When this creature leaves the battlefield, return the exiled card to the battlefield " +
            "under its owner's control."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "109"
        artist = "Wayne England"
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ffc98d09-439e-426b-8403-4a3e12167336.jpg?1783945147"
    }
}
