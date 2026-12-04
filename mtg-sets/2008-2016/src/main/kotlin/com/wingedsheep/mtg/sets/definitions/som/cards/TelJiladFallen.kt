package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope

/**
 * Tel-Jilad Fallen
 * {2}{G}{G}
 * Creature — Phyrexian Elf Warrior
 * 3/1
 *
 * Protection from artifacts
 * Infect
 */
val TelJiladFallen = card("Tel-Jilad Fallen") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Phyrexian Elf Warrior"
    power = 3
    toughness = 1
    oracleText = "Protection from artifacts\n" +
        "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)"

    keywordAbility(KeywordAbility.Protection(ProtectionScope.CardType("Artifact")))
    keywords(Keyword.INFECT)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "130"
        artist = "James Ryman"
        flavorText = "\"No longer am I shackled to antiquity. My new masters will etch a glorious future.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/4/643891b6-23d0-4734-81e0-b315d2d58f50.jpg?1783941715"
    }
}
