package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Dreamscape Artist — Planar Chaos #40
 * {1}{U} · Creature — Human Spellshaper · 1/1
 *
 * {2}{U}, {T}, Discard a card, Sacrifice a land: Search your library for up to two basic land cards,
 * put them onto the battlefield, then shuffle.
 */
val DreamscapeArtist = card("Dreamscape Artist") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Spellshaper"
    power = 1
    toughness = 1
    oracleText = "{2}{U}, {T}, Discard a card, Sacrifice a land: Search your library for up to two basic land cards, " +
        "put them onto the battlefield, then shuffle."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}{U}"),
            Costs.Tap,
            Costs.DiscardCard,
            Costs.Sacrifice(GameObjectFilter.Land),
        )
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.BasicLand,
            count = 2,
            destination = SearchDestination.BATTLEFIELD,
            shuffleAfter = true,
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "40"
        artist = "Jim Murray"
        flavorText = "He's mastered the art of sleight of land."
        imageUri = "https://cards.scryfall.io/normal/front/6/4/6479d22f-1a97-4bc8-a1e1-c3de87429c22.jpg?1783943162"
    }
}
