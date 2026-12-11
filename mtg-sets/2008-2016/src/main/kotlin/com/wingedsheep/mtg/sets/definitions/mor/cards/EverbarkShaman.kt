package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Everbark Shaman — Morningtide #121
 * {4}{G} · Creature — Treefolk Shaman · 3/5
 *
 * {T}, Exile a Treefolk card from your graveyard: Search your library for up to two Forest cards,
 * put them onto the battlefield tapped, then shuffle.
 *
 * "Forest cards" is any card with the Forest subtype, not just basics.
 */
val EverbarkShaman = card("Everbark Shaman") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Treefolk Shaman"
    power = 3
    toughness = 5
    oracleText = "{T}, Exile a Treefolk card from your graveyard: Search your library for up to two " +
        "Forest cards, put them onto the battlefield tapped, then shuffle."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Tap,
            Costs.ExileFromGraveyard(1, GameObjectFilter.Any.withSubtype(Subtype.TREEFOLK)),
        )
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Land.withSubtype(Subtype.FOREST),
            count = 2,
            destination = SearchDestination.BATTLEFIELD,
            entersTapped = true
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "121"
        artist = "Larry MacDougall"
        flavorText = "\"May you rise again, from seed to sapling to sentience.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/7/077ae521-a176-4d93-92b1-89ba674f86e4.jpg?1783942780"
    }
}
