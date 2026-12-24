package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost

val UlamogsDreadsire = card("Ulamog's Dreadsire") {
    manaCost = "{10}"
    colorIdentity = ""
    typeLine = "Creature — Eldrazi"
    power = 10
    toughness = 10
    oracleText = "Vigilance\n" +
        "Ward—Sacrifice a permanent with mana value 1 or greater.\n" +
        "{T}: Create a 10/10 colorless Eldrazi creature token."

    keywords(Keyword.VIGILANCE)

    keywordAbility(KeywordAbility.Ward(WardCost.Sacrifice(GameObjectFilter.Permanent.manaValueAtLeast(1), count = 1)))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.CreateToken(
            power = 10, toughness = 10, count = 1,
            creatureTypes = setOf("Eldrazi"),
            imageUri = "https://cards.scryfall.io/normal/front/2/0/209a3cfb-2c5a-4a9f-87f8-f9f6e290a88b.jpg?1783911128"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Alexander Mokhov"
        flavorText = "\"A general is only as good as their army. Maybe Ulamog is a better leader than I thought.\"\n—Gideon Jura"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5821c21-8133-40f7-a28d-addf64b1e35f.jpg?1783911427"
        ruling("2024-06-07", "If a permanent on the battlefield has {X} in its mana cost, X is 0 when determining its mana value.")
        ruling("2024-06-07", "The mana value of a face-down permanent is 0.")
        ruling("2024-06-07", "The mana value of a token that isn't a copy of another object is 0.")
    }
}
