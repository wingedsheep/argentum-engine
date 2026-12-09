package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustAttack

/**
 * Tattermunge Maniac
 * {R/G}
 * Creature — Goblin Warrior
 * 2 / 1
 *
 * This creature attacks each combat if able.
 */
val TattermungeManiac = card("Tattermunge Maniac") {
    manaCost = "{R/G}"
    typeLine = "Creature — Goblin Warrior"
    power = 2
    toughness = 1
    oracleText = "This creature attacks each combat if able."

    staticAbility {
        ability = MustAttack()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "219"
        artist = "Matt Cavotta"
        flavorText = "It shows up at one meal wearing the carcass of the last."
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88f80d05-0bc9-4f35-afc4-8e2ae81b94df.jpg"
    }
}
