package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.soulshift
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope

val HarbingerOfSpring = card("Harbinger of Spring") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 1
    oracleText = "Protection from non-Spirit creatures\n" +
        "Soulshift 4 (When this creature dies, you may return target Spirit card with mana value 4 or less from your graveyard to your hand.)"

    keywordAbility(KeywordAbility.Protection(ProtectionScope.Subtype("Spirit", "Creature", negated = true)))
    soulshift(4)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "128"
        artist = "Cara Mitten"
        imageUri = "https://cards.scryfall.io/normal/front/1/9/19fd23b5-5e57-44dc-8248-c4b9eb71c4f3.jpg?1783944184"
    }
}
