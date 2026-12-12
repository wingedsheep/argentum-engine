package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Lucent Liminid
 * {3}{W}{W}
 * Enchantment Creature — Elemental
 * 3/3
 *
 * Flying
 */
val LucentLiminid = card("Lucent Liminid") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment Creature — Elemental"
    power = 3
    toughness = 3
    oracleText = "Flying"

    keywords(Keyword.FLYING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "24"
        artist = "Eric Fortune"
        flavorText = "It is a herald of the sun goddess, projected from the hallowed glass whenever her light passes through."
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cd700719-2f65-4fd5-b3aa-3e9402560c79.jpg"
    }
}
