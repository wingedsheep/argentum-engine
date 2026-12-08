package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Dragon's Herald
 * {R}
 * Creature — Goblin Shaman
 * 1/1
 * {2}{R}, {T}, Sacrifice a black creature, a red creature, and a green creature: Search your
 * library for a card named Hellkite Overlord, put it onto the battlefield, then shuffle.
 *
 * Same shape as Angel's Herald: the three sacrifices are atoms of one composite cost, paid by a
 * single disjoint assignment, and none excludes the source, so the Herald — a red creature —
 * may tap and then be sacrificed for the red slot (2008-10-01 rulings).
 */
val DragonsHerald = card("Dragon's Herald") {
    manaCost = "{R}"
    typeLine = "Creature — Goblin Shaman"
    power = 1
    toughness = 1
    oracleText = "{2}{R}, {T}, Sacrifice a black creature, a red creature, and a green creature: " +
        "Search your library for a card named Hellkite Overlord, put it onto the battlefield, then shuffle."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}{R}"),
            Costs.Tap,
            Costs.Sacrifice(GameObjectFilter.Creature.withColor(Color.BLACK)),
            Costs.Sacrifice(GameObjectFilter.Creature.withColor(Color.RED)),
            Costs.Sacrifice(GameObjectFilter.Creature.withColor(Color.GREEN)),
        )
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Any.named("Hellkite Overlord"),
            count = 1,
            destination = SearchDestination.BATTLEFIELD,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "98"
        artist = "Daarken"
        flavorText = "The penultimate step of the ritual involves bathing in a delicious glaze."
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2d5873e8-ba15-4a24-aab8-91f1f390d821.jpg?1783942561"
        ruling("2008-10-01", "To activate the ability, you must sacrifice three different creatures. You can't sacrifice just one three-colored creature, for example.")
        ruling("2008-10-01", "You may sacrifice multicolored creatures as part of the cost of the search ability. If you sacrifice a multicolored creature this way, specify which part of the cost that creature is satisfying.")
        ruling("2008-10-01", "You may sacrifice the Herald itself to help pay for the cost of its ability.")
    }
}
