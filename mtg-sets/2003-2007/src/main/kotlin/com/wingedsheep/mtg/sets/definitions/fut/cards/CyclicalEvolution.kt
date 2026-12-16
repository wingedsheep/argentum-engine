package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Cyclical Evolution
 * {3}{G}{G}
 * Sorcery
 * Target creature gets +3/+3 until end of turn. Exile Cyclical Evolution with three time counters on it.
 * Suspend 3—{2}{G}
 *
 * Reality Strobe's shape with a pump in place of the bounce: the spell exiles itself suspended with
 * three time counters, so it comes back every few turns. If its target is gone by resolution the spell
 * doesn't resolve and goes to the graveyard instead.
 */
val CyclicalEvolution = card("Cyclical Evolution") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Target creature gets +3/+3 until end of turn. Exile Cyclical Evolution with three time " +
        "counters on it.\n" +
        "Suspend 3—{2}{G} (Rather than cast this card from your hand, you may pay {2}{G} and exile it with " +
        "three time counters on it. At the beginning of your upkeep, remove a time counter. When the last is " +
        "removed, you may cast it without paying its mana cost.)"

    keywordAbility(KeywordAbility.suspend("{2}{G}", 3))

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(3, 3, creature)
        selfExile(timeCounters = 3)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "125"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f2b2fa14-b08b-4cb9-bd77-c9da1dfa91d4.jpg?1783943100"
    }
}
