package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Wheel of Fate — Time Spiral #187
 * Sorcery (no mana cost, red color indicator)
 * Suspend 4—{1}{R}
 * Each player discards their hand, then draws seven cards.
 *
 * All hands are discarded as one simultaneous move before the first player draws.
 */
val WheelOfFate = card("Wheel of Fate") {
    manaCost = ""
    colorIdentity = "R"
    colorIndicator = "R"
    typeLine = "Sorcery"
    oracleText = "Suspend 4—{1}{R} (Rather than cast this card from your hand, pay {1}{R} and exile it with " +
        "four time counters on it. At the beginning of your upkeep, remove a time counter. When the last is " +
        "removed, you may cast it without paying its mana cost.)\n" +
        "Each player discards their hand, then draws seven cards."

    spell {
        effect = Effects.Pipeline {
            discard(collectFrom(Player.ActivePlayerFirst) { gather(Zone.HAND) })
            forEachPlayer(Player.ActivePlayerFirst) { run(Effects.DrawCards(7)) }
        }
    }

    keywordAbility(KeywordAbility.suspend("{1}{R}", 4))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "187"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d9eb9fc-0a69-480d-be17-3e80e34c453b.jpg?1783943215"
        ruling(
            "2024-02-02",
            "A card with no mana cost can't be cast normally; you'll need a way to cast it for an alternative " +
                "cost or without paying its mana cost, such as by suspending it."
        )
    }
}
