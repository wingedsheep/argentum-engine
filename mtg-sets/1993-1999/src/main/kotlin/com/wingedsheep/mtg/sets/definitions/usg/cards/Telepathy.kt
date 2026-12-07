package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.OpponentsPlayWithHandsRevealed

/**
 * Telepathy
 * {U}
 * Enchantment
 * Your opponents play with their hands revealed.
 */
val Telepathy = card("Telepathy") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Your opponents play with their hands revealed."

    staticAbility {
        ability = OpponentsPlayWithHandsRevealed
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "102"
        artist = "Matthew D. Wilson"
        flavorText = "\"The most disappointing thing about learning telepathy is finding out how boring people really are.\"\n—Teferi, fourth-level student"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/51729f36-0a0c-47fb-a3bf-22afc78df7a4.jpg"
    }
}
