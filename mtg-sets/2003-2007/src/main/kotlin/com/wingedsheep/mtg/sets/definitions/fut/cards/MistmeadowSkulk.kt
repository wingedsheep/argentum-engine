package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

/**
 * Mistmeadow Skulk
 * {1}{W}
 * Creature — Kithkin Rogue
 * 1 / 1
 *
 * Lifelink, protection from mana value 3 or greater
 *
 * - Mana value is a characteristic, so the protection covers every leg: spells of mana value 3+
 *   and abilities from such sources can't target it, damage from them is prevented, and creatures
 *   of mana value 3+ can't block it. An X spell counts its chosen X; tokens that aren't copies
 *   have mana value 0 and can block it.
 */
val MistmeadowSkulk = card("Mistmeadow Skulk") {
    manaCost = "{1}{W}"
    typeLine = "Creature — Kithkin Rogue"
    power = 1
    toughness = 1
    oracleText = "Lifelink, protection from mana value 3 or greater"

    keywords(Keyword.LIFELINK)
    keywordAbility(KeywordAbility.Protection(ProtectionScope.ManaValue(ComparisonOperator.GTE, 3)))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "27"
        artist = "Omar Rayyan"
        flavorText = "Doyo suspected the boggarts of brewing a plot against his crop, so he scythed away his grain to clear the sightlines."
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f1b45f8f-8f41-426d-b773-1e8cdfbff6f8.jpg?1783943123"
    }
}
