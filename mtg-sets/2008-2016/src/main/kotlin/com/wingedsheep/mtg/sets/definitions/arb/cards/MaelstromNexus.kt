package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Maelstrom Nexus {W}{U}{B}{R}{G}
 * Enchantment
 *
 * The first spell you cast each turn has cascade.
 *
 * "Has cascade" is modelled as a cast trigger on the Nexus (the Wildsear, Scouring Maw / Rain of
 * Riches shape): cascade is itself a "when you cast this spell" trigger (CR 702.85a), so a trigger
 * firing on your first spell of the turn, with [Effects.Cascade] reading that triggering spell's
 * mana value, plays out the same. `castsNth(1)` counts every spell you cast this turn — including
 * any cast before the Nexus was on the battlefield — so a later spell never inherits cascade.
 */
val MaelstromNexus = card("Maelstrom Nexus") {
    manaCost = "{W}{U}{B}{R}{G}"
    colorIdentity = "WUBRG"
    typeLine = "Enchantment"
    oracleText = "The first spell you cast each turn has cascade. (When you cast your first spell, " +
        "exile cards from the top of your library until you exile a nonland card that costs less. " +
        "You may cast it without paying its mana cost. Put the exiled cards on the bottom in a random order.)"

    triggeredAbility {
        trigger = Triggers.you.castsNth(1)
        effect = Effects.Cascade
        description = "Cascade"
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "130"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/425b3c5b-de65-46b2-b26d-347cc31beb4c.jpg?1783942412"
    }
}
