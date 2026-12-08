package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock

/**
 * Shambling Remains
 * {1}{B}{R}
 * Creature — Zombie Horror
 * 4/3
 * This creature can't block.
 * Unearth {B}{R}
 */
val ShamblingRemains = card("Shambling Remains") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Zombie Horror"
    power = 4
    toughness = 3
    oracleText = "This creature can't block.\n" +
        "Unearth {B}{R} ({B}{R}: Return this card from your graveyard to the battlefield. It gains " +
        "haste. Exile it at the beginning of the next end step or if it would leave the battlefield. " +
        "Unearth only as a sorcery.)"

    staticAbility {
        ability = CantBlock()
    }

    unearth("{B}{R}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "124"
        artist = "Nils Hamm"
        imageUri = "https://cards.scryfall.io/normal/front/1/8/183e0fd7-ed58-46e5-86ce-f17d8657417d.jpg?1783942465"
    }
}
