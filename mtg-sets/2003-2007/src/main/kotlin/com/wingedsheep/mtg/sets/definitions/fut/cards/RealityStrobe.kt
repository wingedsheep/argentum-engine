package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Reality Strobe
 * {4}{U}{U}
 * Sorcery
 * Return target permanent to its owner's hand. Exile Reality Strobe with three time counters on it.
 * Suspend 3—{2}{U}
 *
 * The bounce is unrestricted — any permanent, lands and your own included. The spell then exiles
 * itself suspended with three time counters (Chronomantic Escape's shape), so it recurs every few
 * turns; if its target is gone by resolution the spell doesn't resolve and goes to the graveyard
 * instead.
 */
val RealityStrobe = card("Reality Strobe") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Return target permanent to its owner's hand. Exile Reality Strobe with three time " +
        "counters on it.\n" +
        "Suspend 3—{2}{U} (Rather than cast this card from your hand, you may pay {2}{U} and exile it with " +
        "three time counters on it. At the beginning of your upkeep, remove a time counter. When the last is " +
        "removed, you may cast it without paying its mana cost.)"

    keywordAbility(KeywordAbility.suspend("{2}{U}", 3))

    spell {
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.ReturnToHand(permanent)
        selfExile(timeCounters = 3)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "43"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e6d881a-f7b1-471f-bc0b-64a79bb491c9.jpg?1783943119"
    }
}
