package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Angel's Herald
 * {W}
 * Creature — Human Cleric
 * 1/1
 * {2}{W}, {T}, Sacrifice a green creature, a white creature, and a blue creature: Search your
 * library for a card named Empyrial Archangel, put it onto the battlefield, then shuffle.
 *
 * The three sacrifices are three atoms of one composite cost, paid by a single disjoint
 * assignment: a multicolored creature fills only one slot, so three different creatures are
 * always needed (2008-10-01 rulings). None of the atoms excludes the source, so the Herald —
 * a white creature — may tap and then be sacrificed for the white slot.
 */
val AngelsHerald = card("Angel's Herald") {
    manaCost = "{W}"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 1
    oracleText = "{2}{W}, {T}, Sacrifice a green creature, a white creature, and a blue creature: " +
        "Search your library for a card named Empyrial Archangel, put it onto the battlefield, then shuffle."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}{W}"),
            Costs.Tap,
            Costs.Sacrifice(GameObjectFilter.Creature.withColor(Color.GREEN)),
            Costs.Sacrifice(GameObjectFilter.Creature.withColor(Color.WHITE)),
            Costs.Sacrifice(GameObjectFilter.Creature.withColor(Color.BLUE)),
        )
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Any.named("Empyrial Archangel"),
            count = 1,
            destination = SearchDestination.BATTLEFIELD,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "2"
        artist = "Greg Staples"
        flavorText = "Rigorous faith and belief are rewarded on occasion, and richly so."
        imageUri = "https://cards.scryfall.io/normal/front/3/6/36197ed0-4382-4de3-8359-73cb74edc78b.jpg?1783942584"
        ruling("2008-10-01", "To activate the ability, you must sacrifice three different creatures. You can't sacrifice just one three-colored creature, for example.")
        ruling("2008-10-01", "You may sacrifice multicolored creatures as part of the cost of the search ability. If you sacrifice a multicolored creature this way, specify which part of the cost that creature is satisfying.")
        ruling("2008-10-01", "You may sacrifice the Herald itself to help pay for the cost of its ability.")
    }
}
