package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Viscera Dragger
 * {3}{B}
 * Creature — Zombie Ogre Warrior
 * 3/3
 * Cycling {2}
 * Unearth {1}{B}
 */
val VisceraDragger = card("Viscera Dragger") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Ogre Warrior"
    power = 3
    toughness = 3
    oracleText = "Cycling {2} ({2}, Discard this card: Draw a card.)\n" +
        "Unearth {1}{B} ({1}{B}: Return this card from your graveyard to the battlefield. It gains haste. " +
        "Exile it at the beginning of the next end step or if it would leave the battlefield. " +
        "Unearth only as a sorcery.)"

    keywordAbility(KeywordAbility.cycling("{2}"))

    unearth("{1}{B}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "92"
        artist = "Ralph Horsley"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d6d2d84-7141-4485-8379-b3c71af47cd1.jpg?1783942563"
    }
}
