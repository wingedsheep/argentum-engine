package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Delay
 * {1}{U}
 * Instant
 * Counter target spell. If the spell is countered this way, exile it with three time counters on
 * it instead of putting it into its owner's graveyard. If it doesn't have suspend, it gains suspend.
 *
 * The time counters and suspend go only on a spell this actually countered *and* exiled: one that
 * can't be countered stays on the stack, and one another replacement sent elsewhere gets nothing.
 * The card's owner counts it down and casts it, whoever cast Delay.
 */
val Delay = card("Delay") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell. If the spell is countered this way, exile it with three time counters on it " +
        "instead of putting it into its owner's graveyard. If it doesn't have suspend, it gains suspend. " +
        "(At the beginning of its owner's upkeep, they remove a time counter. When the last is removed, they may " +
        "play it without paying its mana cost. If it's a creature, it has haste.)"

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.Pipeline {
            val countered = runStoringCollection { Effects.CounterSpellToExile(storeCounteredAs = it) }
            run(
                Effects.If(
                    Conditions.CollectionContainsMatch(countered, GameObjectFilter.Any.currentlyIn(Zone.EXILE)),
                    Effects.Suspend(countered.asTarget, timeCounters = 3),
                )
            )
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "35"
        artist = "Ron Spears"
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e821d337-4bc5-4401-ac9b-34adf4012b73.jpg?1783943122"
        ruling("2021-03-19", "If the target spell was cast with flashback, Delay's effect will exile it, not the flashback effect. The card will get time counters and gain suspend (if it didn't already have suspend).")
        ruling("2021-03-19", "If the target spell is face down, it'll be exiled face up. It can't be cast face down when casting it without paying its mana cost.")
        ruling("2021-03-19", "When the last time counter is removed from the exiled card, it's cast as a completely new spell. Modes and targets are chosen again. If the spell has any mandatory additional costs, they must be paid again. If they can't be, the spell can't be cast and stays exiled.")
    }
}
