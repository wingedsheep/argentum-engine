package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope


/**
 * Voice of Duty
 * {3}{W}
 * Creature — Angel
 * 2/2
 * Flying, protection from green
 */
val VoiceOfDuty = card("Voice of Duty") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    oracleText = "Flying, protection from green"
    power = 2
    toughness = 2
    keywords(Keyword.FLYING)
    keywordAbility(KeywordAbility.Protection(ProtectionScope.Color(Color.GREEN)))
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "23"
        artist = "Mark Zug"
        flavorText = "\"Next to Law is Duty, and Duty must be obeyed. If the frame of Duty is broken, none shall weave life's fabric.\"\n—*Song of All*, canto 167"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c648e59-c872-4e04-b45f-2729b42410af.jpg"
    }
}
