package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells

/**
 * Cast Through Time
 * {4}{U}{U}{U}
 * Enchantment
 * Instant and sorcery spells you control have rebound.
 *
 * The grant is read as each spell resolves (rebound's exile-on-resolve), so a spell whose
 * controller no longer controls Cast Through Time by then goes to the graveyard as usual.
 */
val CastThroughTime = card("Cast Through Time") {
    manaCost = "{4}{U}{U}{U}"
    typeLine = "Enchantment"
    oracleText = "Instant and sorcery spells you control have rebound. (Exile the spell as it resolves if you " +
        "cast it from your hand. At the beginning of your next upkeep, you may cast that card from exile " +
        "without paying its mana cost.)"

    staticAbility {
        ability = GrantKeywordToOwnSpells(
            keyword = Keyword.REBOUND,
            spellFilter = GameObjectFilter.InstantOrSorcery
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "55"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c9850489-c056-4b17-8743-a5b514d8edf4.jpg?1783942000"
    }
}
