package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Akrasan Squire — Shards of Alara #1 (canonical printing)
 * {W} · Creature — Human Soldier · 1/1
 *
 * Exalted
 */
val AkrasanSquire = card("Akrasan Squire") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    oracleText = "Exalted (Whenever a creature you control attacks alone, that creature gets +1/+1 until end of turn.)"
    power = 1
    toughness = 1

    keywords(Keyword.EXALTED)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "1"
        artist = "Todd Lockwood"
        flavorText = "Bant's armies are primarily composed of members of the Mortar caste, loyal commoners " +
            "who haven't yet earned a sigil."
        imageUri = "https://cards.scryfall.io/normal/front/5/9/59fdc045-b938-4321-aec3-51685cbbaa52.jpg?1783942584"
    }
}
