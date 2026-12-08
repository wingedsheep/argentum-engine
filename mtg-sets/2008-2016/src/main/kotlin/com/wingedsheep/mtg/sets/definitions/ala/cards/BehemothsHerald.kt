package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Behemoth's Herald
 * {G}
 * Creature — Elf Shaman
 * 1/1
 * {2}{G}, {T}, Sacrifice a red creature, a green creature, and a white creature: Search your
 * library for a card named Godsire, put it onto the battlefield, then shuffle.
 *
 * Same shape as Angel's Herald: the three sacrifices are atoms of one composite cost, paid by a
 * single disjoint assignment, and none excludes the source, so the Herald — a green creature —
 * may tap and then be sacrificed for the green slot (2008-10-01 rulings).
 */
val BehemothsHerald = card("Behemoth's Herald") {
    manaCost = "{G}"
    typeLine = "Creature — Elf Shaman"
    power = 1
    toughness = 1
    oracleText = "{2}{G}, {T}, Sacrifice a red creature, a green creature, and a white creature: " +
        "Search your library for a card named Godsire, put it onto the battlefield, then shuffle."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}{G}"),
            Costs.Tap,
            Costs.Sacrifice(GameObjectFilter.Creature.withColor(Color.RED)),
            Costs.Sacrifice(GameObjectFilter.Creature.withColor(Color.GREEN)),
            Costs.Sacrifice(GameObjectFilter.Creature.withColor(Color.WHITE)),
        )
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Any.named("Godsire"),
            count = 1,
            destination = SearchDestination.BATTLEFIELD,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "124"
        artist = "Paolo Parente"
        flavorText = "\"Mine is an insatiable god, with appetites as magnificent as the jungle itself.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b51e84d7-bf9f-454f-bdcd-a2458b1b5b33.jpg?1783942555"
        ruling("2008-10-01", "To activate the ability, you must sacrifice three different creatures. You can't sacrifice just one three-colored creature, for example.")
        ruling("2008-10-01", "You may sacrifice multicolored creatures as part of the cost of the search ability. If you sacrifice a multicolored creature this way, specify which part of the cost that creature is satisfying.")
        ruling("2008-10-01", "You may sacrifice the Herald itself to help pay for the cost of its ability.")
    }
}
