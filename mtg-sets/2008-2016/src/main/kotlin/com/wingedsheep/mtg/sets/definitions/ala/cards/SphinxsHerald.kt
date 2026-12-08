package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Sphinx's Herald
 * {U}
 * Artifact Creature — Vedalken Wizard
 * 1/1
 * {2}{U}, {T}, Sacrifice a white creature, a blue creature, and a black creature: Search your
 * library for a card named Sphinx Sovereign, put it onto the battlefield, then shuffle.
 *
 * Same shape as Angel's Herald: the three sacrifices are atoms of one composite cost, paid by a
 * single disjoint assignment, and none excludes the source, so the Herald — a blue creature —
 * may tap and then be sacrificed for the blue slot (2008-10-01 rulings).
 */
val SphinxsHerald = card("Sphinx's Herald") {
    manaCost = "{U}"
    typeLine = "Artifact Creature — Vedalken Wizard"
    power = 1
    toughness = 1
    oracleText = "{2}{U}, {T}, Sacrifice a white creature, a blue creature, and a black creature: " +
        "Search your library for a card named Sphinx Sovereign, put it onto the battlefield, then shuffle."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}{U}"),
            Costs.Tap,
            Costs.Sacrifice(GameObjectFilter.Creature.withColor(Color.WHITE)),
            Costs.Sacrifice(GameObjectFilter.Creature.withColor(Color.BLUE)),
            Costs.Sacrifice(GameObjectFilter.Creature.withColor(Color.BLACK)),
        )
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Any.named("Sphinx Sovereign"),
            count = 1,
            destination = SearchDestination.BATTLEFIELD,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "58"
        artist = "Dan Murayama Scott"
        flavorText = "He calls a riddle through the gaps of cloven clouds, hoping for an answer."
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd7e2501-2d36-41eb-a77a-747b62affc09.jpg?1783942571"
        ruling("2008-10-01", "The only difference between a colored artifact and a colorless artifact is, obviously, its color. Unlike most artifacts, a colored artifact requires colored mana to cast. Also unlike most artifacts, a colored artifact has a color in all zones. It will interact with cards that care about color. Other than that, a colored artifact behaves just like any other artifact. It will interact as normal with any card that cares about artifacts, such as Shatter or Arcbound Ravager.")
        ruling("2008-10-01", "To activate the ability, you must sacrifice three different creatures. You can't sacrifice just one three-colored creature, for example.")
        ruling("2008-10-01", "You may sacrifice multicolored creatures as part of the cost of the search ability. If you sacrifice a multicolored creature this way, specify which part of the cost that creature is satisfying.")
        ruling("2008-10-01", "You may sacrifice the Herald itself to help pay for the cost of its ability.")
    }
}
