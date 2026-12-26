package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Churning Eddy — Torment #32
 * {3}{U} · Sorcery
 *
 * Return target creature and target land to their owners' hands.
 *
 * Both leave in one move, so their leaves-the-battlefield abilities see each other go (CR 603.10a).
 * A creature that is also a land can be both targets (CR 115.3), and if one target is illegal the
 * other still returns (CR 608.2b).
 */
val ChurningEddy = card("Churning Eddy") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Return target creature and target land to their owners' hands."

    spell {
        target(TargetFilter.Creature)
        target(TargetFilter.Land)
        effect = Effects.Pipeline { toHand(gather(CardSource.ChosenTargets)) }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "32"
        artist = "Thomas M. Baxa"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd28bc8e-842f-4788-92a0-3019e3c2385f.jpg?1783945164"
    }
}
