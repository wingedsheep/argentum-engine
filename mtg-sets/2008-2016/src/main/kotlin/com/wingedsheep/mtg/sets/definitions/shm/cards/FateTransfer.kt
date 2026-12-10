package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Fate Transfer
 * {1}{U/B}
 * Instant
 * Move all counters from target creature onto another target creature.
 *
 * One requirement of two creatures (`count = 2`, distinct by construction — "another"); the first
 * is the source, the second the destination. `MoveAllCounters` moves every kind of counter. If
 * either target is illegal on resolution the executor resolves it to nothing and no counters move.
 */
val FateTransfer = card("Fate Transfer") {
    manaCost = "{1}{U/B}"
    typeLine = "Instant"
    oracleText = "Move all counters from target creature onto another target creature."

    spell {
        val (source, destination) = targets(TargetFilter.Creature, count = 2)
        effect = Effects.MoveAllCounters(source = source, destination = destination)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "161"
        artist = "Wayne England"
        flavorText = "\"The cinders find strength in suffering, the elves in beauty. But if you make an " +
            "elf suffer, he gets weaker. I wonder what happens if you make a cinder beautiful?\"\n" +
            "—Hrugash, leech bonder"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3e052cde-985a-401f-828a-2d98511bbcd5.jpg?1783942732"
        ruling("2008-05-01", "Fate Transfer moves any kind of counters, not just -1/-1 counters.")
        ruling("2008-05-01", "If either one of the targets becomes illegal (because it leaves the battlefield or for any other reason) by the time Fate Transfer resolves, the counters don't move. If both targets become illegal, Fate Transfer doesn't resolve.")
    }
}
