package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Slithery Stalker — Torment #84
 * {1}{B}{B} · Creature — Nightmare Horror · 1/1
 *
 * Swampwalk
 * When this creature enters, exile target green or white creature an opponent controls.
 * When this creature leaves the battlefield, return the exiled card to the battlefield under its
 * owner's control.
 *
 * Two separate linked triggers (CR 607.2a), as on [FacelessButcher]: if Slithery Stalker leaves before
 * the first resolves, the second finds nothing and the creature is exiled for good. The exile is
 * mandatory; with no legal target the trigger is removed from the stack (CR 603.3d).
 */
val SlitheryStalker = card("Slithery Stalker") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Nightmare Horror"
    power = 1
    toughness = 1
    oracleText = "Swampwalk (This creature can't be blocked as long as defending player controls a Swamp.)\n" +
        "When this creature enters, exile target green or white creature an opponent controls.\n" +
        "When this creature leaves the battlefield, return the exiled card to the battlefield under its " +
        "owner's control."

    keywords(Keyword.SWAMPWALK)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val creature = target(
            TargetFilter.Creature.withAnyColor(Color.GREEN, Color.WHITE).opponentControls()
        )
        effect = Effects.ExileLinkedToSource(creature)
        description = "When this creature enters, exile target green or white creature an opponent controls."
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ReturnLinkedExileUnderOwnersControl()
        description = "When this creature leaves the battlefield, return the exiled card to the battlefield " +
            "under its owner's control."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "84"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c875bb6-55bb-41cc-8825-8011581ff001.jpg?1783945152"
    }
}
