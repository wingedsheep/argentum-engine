package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope

val HandOfCruelty = card("Hand of Cruelty") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Samurai"
    power = 2
    toughness = 2
    oracleText = "Protection from white\n" +
        "Bushido 1 (Whenever this creature blocks or becomes blocked, it gets +1/+1 until end of turn.)"

    keywordAbility(KeywordAbility.Protection(ProtectionScope.Color(Color.WHITE)))
    keywordAbility(KeywordAbility.bushido(1))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "71"
        artist = "Kev Walker"
        flavorText = "\"The sword is just a tool. It is the samurai's hand that delivers death.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee194055-579a-4977-900e-e976259552ab.jpg?1783944155"
    }
}
