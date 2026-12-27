package com.wingedsheep.mtg.sets.definitions.tmc.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val LeonardoWorldlyWarrior = card("Leonardo, Worldly Warrior") {
    manaCost = "{7}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Mutant Ninja Turtle"
    power = 5
    toughness = 5
    oracleText = "Affinity for creatures (This spell costs {1} less to cast for each creature you control.)\n" +
        "Double strike (This creature deals both first-strike and regular combat damage.)"

    keywordAbility(KeywordAbility.Affinity(CardType.CREATURE))

    keywords(Keyword.DOUBLE_STRIKE)

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "101"
        artist = "Nathaniel Himawan"
        flavorText = "\"Push yourself beyond your limits, to a place where there are no limits!\""
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6913056-de4a-45ac-a731-b478bdad6754.jpg?1783904140"
        ruling("2026-01-27", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying, add any cost increases, then apply any cost reductions (such as that of Leonardo's first ability). The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
        ruling("2026-01-27", "This card has received an update to its Oracle text. Specifically, its first ability is now affinity for creatures, as written above.")
    }
}
