package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Haze of Rage — Future Sight #100 (canonical printing)
 * {1}{R} · Sorcery
 *
 * Buyback {2}
 * Creatures you control get +1/+0 until end of turn.
 * Storm
 *
 * The pump snapshots "creatures you control" as each spell or copy resolves (CR 611.2c), so a
 * creature that arrives later in the turn gets nothing. Storm copies aren't cards: only the cast
 * Haze returns to hand for its buyback; the copies simply cease to exist as they leave the stack.
 */
val HazeOfRage = card("Haze of Rage") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Buyback {2} (You may pay an additional {2} as you cast this spell. If you do, put this card into your hand as it resolves.)\n" +
        "Creatures you control get +1/+0 until end of turn.\n" +
        "Storm (When you cast this spell, copy it for each spell cast before it this turn.)"

    keywordAbility(KeywordAbility.buyback("{2}"))

    spell {
        effect = Patterns.Group.modifyStatsForAll(
            1, 0,
            GroupFilter(GameObjectFilter.Creature.youControl())
        )
    }

    keywords(Keyword.STORM)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "100"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/846134c0-5a8d-4ccb-8451-db29b70be3f5.jpg?1783943106"
        ruling("2021-03-19", "Haze of Rage affects only creatures you control at the time it resolves. Creatures you begin to control later in the turn won't get +1/+0.")
        ruling("2021-03-19", "Each time you cast Haze of Rage in a turn, its storm ability will trigger. Each spell you cast before it will be considered when determining how many copies are created, but previous times you created copies of a spell will not.")
    }
}
