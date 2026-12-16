package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Riftsweeper
 * {1}{G}
 * Creature — Elf Shaman
 * 2/2
 * When this creature enters, choose target face-up exiled card. Its owner shuffles it into their library.
 *
 * The target is any face-up card in any player's exile (`faceUp()` excludes foretold, hideaway and
 * other face-down exiled cards). The shuffle goes to the card's owner's library; leaving exile strips
 * its time counters and suspended status (the ruling).
 */
val Riftsweeper = card("Riftsweeper") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Shaman"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, choose target face-up exiled card. " +
        "Its owner shuffles it into their library."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val exiledCard = target(TargetFilter(GameObjectFilter.Any.faceUp()).inZone(Zone.EXILE))
        effect = Effects.ShuffleIntoLibrary(exiledCard)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "136"
        artist = "Brian Despain"
        flavorText = "\"Beings of the rifts are not natural. No longer will these abominations tread upon the body of Gaea.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/4/847dbbbc-e069-4a90-bc47-c28418bb8540.jpg?1783943097"
        ruling("2007-05-01", "It doesn't matter why the card was exiled or who owns it.")
        ruling("2007-05-01", "If Riftsweeper affects a suspended card, the card loses its time counters and is no longer suspended.")
    }
}
