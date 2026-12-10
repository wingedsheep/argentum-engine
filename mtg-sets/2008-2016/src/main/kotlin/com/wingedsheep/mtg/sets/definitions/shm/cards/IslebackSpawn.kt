package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Isleback Spawn
 * {5}{U}{U}
 * Creature — Kraken
 * 4/8
 * Shroud
 * This creature gets +4/+8 as long as a library has twenty or fewer cards in it.
 *
 * "A library" is an existential over every player's library, yours included, and the bonus
 * applies once however many libraries qualify (2008-05-01 ruling). Same gate as Shelldock Isle:
 * the greatest, among all players, of a per-player 0/1 indicator "my library holds twenty or
 * fewer" — summing every library or reading only yours would both be wrong.
 * [DynamicAmounts.greatestAmongPlayers] rebinds [Player.You] to the player being measured.
 */
val IslebackSpawn = card("Isleback Spawn") {
    manaCost = "{5}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Kraken"
    power = 4
    toughness = 8
    oracleText = "Shroud (This creature can't be the target of spells or abilities.)\n" +
        "This creature gets +4/+8 as long as a library has twenty or fewer cards in it."

    keywords(Keyword.SHROUD)

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(4, 8, Filters.Self),
            condition = Conditions.CompareAmounts(
                DynamicAmounts.greatestAmongPlayers(
                    DynamicAmounts.conditional(
                        condition = Conditions.CompareAmounts(
                            DynamicAmounts.zone(Player.You, Zone.LIBRARY).count(),
                            ComparisonOperator.LTE,
                            20
                        ),
                        ifTrue = 1,
                        ifFalse = 0
                    ),
                    players = Player.Each
                ),
                ComparisonOperator.GTE,
                1
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Mark Tedin"
        flavorText = "The more deadly the lake monster, the shorter the tale."
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e769b1b2-c2a9-4db1-bf1f-01863aa2cd0b.jpg?1783942760"
        ruling("2008-05-01", "It doesn't matter which library has twenty or fewer cards in it, and you don't have to specify a library. If multiple libraries have twenty or fewer cards in them, Isleback Spawn will still get its bonus only once.")
    }
}
