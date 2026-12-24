package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val BlastFurnaceHellkite = card("Blast-Furnace Hellkite") {
    manaCost = "{7}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 5
    toughness = 5
    oracleText = "Artifact offering (You may cast this spell as though it had flash by sacrificing an artifact and " +
        "paying the difference in mana costs between this and the sacrificed artifact. Mana cost includes " +
        "color.)\n" +
        "Flying, double strike\n" +
        "Creatures attacking your opponents have double strike."

    keywordAbility(KeywordAbility.offering("Artifact", "{7}{R}{R}", GameObjectFilter.Artifact))

    keywords(Keyword.FLYING, Keyword.DOUBLE_STRIKE)

    staticAbility {
        ability = GrantKeyword(Keyword.DOUBLE_STRIKE, GroupFilter(GameObjectFilter.Creature.attackingAnOpponent()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Aldo Domínguez"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/04c349f2-69b1-48dd-a547-f2b55f542700.jpg?1783919718"
        ruling("2022-10-14", "Blast-Furnace Hellkite’s last ability applies to any creature that is attacking one of your opponents, even if another opponent controls that creature.")
        ruling("2022-10-14", "When you cast a spell with offering by sacrificing a permanent, generic mana in the sacrificed permanent’s mana cost reduces only generic mana in the spell’s total cost. Colored and colorless mana in the sacrificed permanent’s mana cost reduces mana of the same type in spell’s total cost, and any excess reduces the spell’s total cost by that much generic mana. The total cost of the spell can’t be reduced to less than {0}.")
    }
}
