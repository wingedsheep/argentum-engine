package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Spin into Myth
 * {4}{U}
 * Instant
 *
 * Put target creature on top of its owner's library, then fateseal 2. (To fateseal 2, look at the
 * top two cards of an opponent's library, then put any number of them on the bottom of that
 * player's library and the rest on top in any order.)
 *
 * Anchor to the Aether's shape with fateseal in place of scry. The opponent is chosen on
 * resolution, after the creature has moved, and needn't be the creature's owner (ruling) — so when
 * it is, the fateseal sees the creature as one of the two cards and may bury it on the bottom.
 */
val SpinIntoMyth = card("Spin into Myth") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Put target creature on top of its owner's library, then fateseal 2. " +
        "(To fateseal 2, look at the top two cards of an opponent's library, then put any number " +
        "of them on the bottom of that player's library and the rest on top in any order.)"

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.PutOnTopOfLibrary(t) then Patterns.Library.fateseal(2)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "60"
        artist = "David Day"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/0808b800-9f5f-42ef-8cd0-c04e64945adf.jpg?1783943115"
        ruling("2007-05-01", "The opponent chosen for the fateseal action doesn't have to be the player who controlled the target creature.")
    }
}
