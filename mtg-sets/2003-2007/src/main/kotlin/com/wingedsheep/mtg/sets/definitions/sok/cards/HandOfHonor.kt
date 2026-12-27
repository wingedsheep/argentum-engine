package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope

val HandOfHonor = card("Hand of Honor") {
    manaCost = "{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Samurai"
    power = 2
    toughness = 2
    oracleText = "Protection from black\n" +
        "Bushido 1 (Whenever this creature blocks or becomes blocked, it gets +1/+1 until end of turn.)"

    keywordAbility(KeywordAbility.Protection(ProtectionScope.Color(Color.BLACK)))
    keywordAbility(KeywordAbility.bushido(1))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "12"
        artist = "Kev Walker"
        flavorText = "\"The sword is just a tool. It is the samurai's hand that brings it to life.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/d/ddef832c-b2be-4fa6-8d66-ac0d442f2d7d.jpg?1783944172"
    }
}
