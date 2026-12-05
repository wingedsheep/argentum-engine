package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope

/**
 * Horizon Drake
 * {1}{U}{U}
 * Creature — Drake
 * 3/1
 * Flying, protection from lands
 *
 * "Protection from lands" is a [ProtectionScope.CardType] of `"Land"` — it stops damage from,
 * blocking by, and targeting by lands (e.g. animated manlands and land abilities).
 */
val HorizonDrake = card("Horizon Drake") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Drake"
    power = 3
    toughness = 1
    oracleText = "Flying, protection from lands"

    keywords(Keyword.FLYING)
    keywordAbility(KeywordAbility.Protection(ProtectionScope.CardType("Land")))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "30"
        artist = "Adi Granov"
        flavorText = "Using thermal updrafts and gravity currents, drakes eat and sleep in the air. " +
            "Some never touch the ground from birth until death."
        imageUri = "https://cards.scryfall.io/normal/front/0/2/022f07c5-c644-41cd-9434-a57068f73ab2.jpg"
    }
}
