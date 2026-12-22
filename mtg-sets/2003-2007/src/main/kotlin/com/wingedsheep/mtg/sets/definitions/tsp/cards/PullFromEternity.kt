package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Pull from Eternity — Time Spiral #35
 * {W} · Instant · Uncommon
 *
 * Put target face-up exiled card into its owner's graveyard.
 *
 * The target is any face-up card in any player's exile, as Riftsweeper's is; `faceUp()` keeps
 * foretold, hideaway and other face-down exiled cards out. Leaving exile strips a suspended card's
 * time counters and suspended status without removing the last counter, so suspend's cast ability
 * doesn't trigger.
 */
val PullFromEternity = card("Pull from Eternity") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Put target face-up exiled card into its owner's graveyard."

    spell {
        val exiledCard = target(TargetFilter(GameObjectFilter.Any.faceUp()).inZone(Zone.EXILE))
        effect = Effects.Move(exiledCard, Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "35"
        artist = "Ron Spears"
        flavorText = "It is best to conquer dragons before they hatch.\n—Femeref adage"
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3d218091-d218-41ad-b666-c8ab3de7160a.jpg?1783943250"
        ruling("2006-09-25", "Pull from Eternity targets a card in the exile zone. A card is only face down in the exile zone if the effect that put it there specifically says so.")
        ruling("2006-09-25", "If Pull from Eternity affects a suspended card, the card loses its time counters and is no longer suspended. (This doesn't trigger the last ability of suspend.)")
        ruling("2006-09-25", "If Pull from Eternity affects a card that's haunting a creature, the haunt effect ends.")
    }
}
