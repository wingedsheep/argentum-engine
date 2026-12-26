package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter


/**
 * Rathi Assassin
 * {2}{B}{B}
 * Creature — Phyrexian Zombie Mercenary Assassin
 * 2/2
 * {1}{B}{B}, {T}: Destroy target tapped nonblack creature.
 * {3}, {T}: Search your library for a Mercenary permanent card with mana value 3 or less, put it onto the battlefield, then shuffle.
 */
val RathiAssassin = card("Rathi Assassin") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Zombie Mercenary Assassin"
    oracleText = "{1}{B}{B}, {T}: Destroy target tapped nonblack creature.\n{3}, {T}: Search your library for a Mercenary permanent card with mana value 3 or less, put it onto the battlefield, then shuffle."
    power = 2
    toughness = 2
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}{B}"), Costs.Tap)
        val t = target(TargetFilter.Creature.notColor(Color.BLACK).tapped())
        effect = Effects.Move(t, Zone.GRAVEYARD, byDestruction = true)
    }
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Permanent.withSubtype("Mercenary").manaValueAtMost(3),
            count = 1,
            destination = SearchDestination.BATTLEFIELD
        )
    }
    metadata {
        rarity = Rarity.RARE
        collectorNumber = "67"
        artist = "Dana Knutson"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3e3597c3-3053-49f8-ab7e-a774e2fb082f.jpg"
    }
}
