package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Nip Gwyllion
 * {W/B}
 * Creature — Hag
 * 1/1
 * Lifelink
 */
val NipGwyllion = card("Nip Gwyllion") {
    manaCost = "{W/B}"
    colorIdentity = "WB"
    typeLine = "Creature — Hag"
    power = 1
    toughness = 1
    oracleText = "Lifelink (Damage dealt by this creature also causes you to gain that much life.)"

    keywords(Keyword.LIFELINK)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "92"
        artist = "Alex Horley-Orlandelli"
        flavorText = "Once your life and all your worldly possessions have been surrendered to her, " +
            "a gwyllion can be surprisingly civilized."
        imageUri = "https://cards.scryfall.io/normal/front/0/1/019ad92d-8803-4569-98c8-4a7416799cfc.jpg"
    }
}
