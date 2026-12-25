package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells

/**
 * Thrumming Stone
 * {5}
 * Legendary Artifact
 *
 * Spells you cast have ripple 4.
 *
 * A spell that already has ripple triggers both abilities.
 */
val ThrummingStone = card("Thrumming Stone") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Legendary Artifact"
    oracleText = "Spells you cast have ripple 4. (Whenever you cast a spell, you may reveal the top four " +
        "cards of your library. You may cast spells with the same name as that spell from among the revealed " +
        "cards without paying their mana costs. Put the rest on the bottom of your library.)"

    staticAbility {
        ability = GrantKeywordToOwnSpells(Keyword.RIPPLE, GameObjectFilter.Any, keywordParameter = 4)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "142"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/31412335-110c-449a-9c2f-bff8763a6504.jpg?1783943318"
    }
}
