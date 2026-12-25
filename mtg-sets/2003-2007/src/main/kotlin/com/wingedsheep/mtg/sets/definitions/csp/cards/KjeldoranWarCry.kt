package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Kjeldoran War Cry
 * {1}{W}
 * Instant
 * Creatures you control get +X/+X until end of turn, where X is 1 plus the number of cards named
 * Kjeldoran War Cry in all graveyards.
 *
 * Both X and the set of affected creatures are fixed as this resolves.
 */
val KjeldoranWarCry = card("Kjeldoran War Cry") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Creatures you control get +X/+X until end of turn, where X is 1 plus the number of cards named " +
        "Kjeldoran War Cry in all graveyards."

    spell {
        val x = 1 + DynamicAmounts.count(
            Player.Each, Zone.GRAVEYARD, GameObjectFilter.Any.named("Kjeldoran War Cry")
        )
        effect = Patterns.Group.modifyStatsForAll(x, x, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "13"
        artist = "Michael Phillippi"
        flavorText = "King Darien's breath crystallized and fell to the frozen battlefield, but its command carried true to all soldiers of New Argive."
        imageUri = "https://cards.scryfall.io/normal/front/3/2/320b2b02-a3ff-4f68-93e6-8539d7caa005.jpg?1783943369"
    }
}
