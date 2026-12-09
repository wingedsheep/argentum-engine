package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Bloom Tender
 * {1}{G}
 * Creature — Elf Druid
 * 1/1
 *
 * Vivid — {T}: For each color among permanents you control, add one mana of that color.
 *
 * Oracle errata: the "Vivid" ability word was added when the card was reprinted in Lorwyn Eclipsed.
 */
val BloomTender = card("Bloom Tender") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Druid"
    power = 1
    toughness = 1
    oracleText = "Vivid — {T}: For each color among permanents you control, add one mana of that color."

    keywords(Keyword.VIVID)

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddOneManaOfEachColorAmong(GameObjectFilter.Permanent.youControl())
        manaAbility = true
        description = "Vivid — {T}: For each color among permanents you control, add one mana of that color."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "66"
        artist = "Chippy"
        flavorText = "Beauty is a seed, waiting to blossom under her capable hands."
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d7cc2828-dfe7-410b-9735-10bb7211f0f5.jpg?1783942680"
        ruling("2025-11-17", "Bloom Tender can't produce colorless mana, even if you control a colorless permanent.")
        ruling("2025-11-17", "For each color (white, blue, black, red, and green), check to see if you control a permanent of that color. You can count the same permanent for multiple colors. For example, if you control a green enchantment and a white-black creature, Bloom Tender's ability produces {W}{B}{G}.")
        ruling("2025-11-17", "Bloom Tender won't produce more than one mana of any particular color. At most, it will produce {W}{U}{B}{R}{G}.")
    }
}
