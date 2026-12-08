package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Demon's Herald
 * {B}
 * Creature — Human Wizard
 * 1/1
 * {2}{B}, {T}, Sacrifice a blue creature, a black creature, and a red creature: Search your
 * library for a card named Prince of Thralls, put it onto the battlefield, then shuffle.
 *
 * Same shape as Angel's Herald: the three sacrifices are atoms of one composite cost, paid by a
 * single disjoint assignment, and none excludes the source, so the Herald — a black creature —
 * may tap and then be sacrificed for the black slot (2008-10-01 rulings).
 */
val DemonsHerald = card("Demon's Herald") {
    manaCost = "{B}"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "{2}{B}, {T}, Sacrifice a blue creature, a black creature, and a red creature: " +
        "Search your library for a card named Prince of Thralls, put it onto the battlefield, then shuffle."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}{B}"),
            Costs.Tap,
            Costs.Sacrifice(GameObjectFilter.Creature.withColor(Color.BLUE)),
            Costs.Sacrifice(GameObjectFilter.Creature.withColor(Color.BLACK)),
            Costs.Sacrifice(GameObjectFilter.Creature.withColor(Color.RED)),
        )
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Any.named("Prince of Thralls"),
            count = 1,
            destination = SearchDestination.BATTLEFIELD,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "72"
        artist = "Karl Kopinski"
        flavorText = "\"May these deaths be the first of many.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f5aa309e-5df3-4419-9e9c-3fd928c1e360.jpg?1783942567"
        ruling("2008-10-01", "To activate the ability, you must sacrifice three different creatures. You can't sacrifice just one three-colored creature, for example.")
        ruling("2008-10-01", "You may sacrifice multicolored creatures as part of the cost of the search ability. If you sacrifice a multicolored creature this way, specify which part of the cost that creature is satisfying.")
        ruling("2008-10-01", "You may sacrifice the Herald itself to help pay for the cost of its ability.")
    }
}
