package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells
import com.wingedsheep.sdk.scripting.references.Player

val AbaddonTheDespoiler = card("Abaddon the Despoiler") {
    manaCost = "{2}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Astartes Warrior"
    power = 5
    toughness = 5
    oracleText = "Trample\n" +
        "Mark of Chaos Ascendant — During your turn, spells you cast from your hand with mana value X or " +
        "less have cascade, where X is the total amount of life your opponents have lost this turn."

    keywords(Keyword.TRAMPLE)

    staticAbility {
        ability = GrantKeywordToOwnSpells(
            keyword = Keyword.CASCADE, fromZone = Zone.HAND,
            spellFilter = GameObjectFilter.Any.manaValueAtMostDynamic(DynamicAmounts.lifeLostThisTurn(Player.EachOpponent))
        )
        condition = Conditions.IsYourTurn
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Johan Grenier"
        flavorText = "Under his rule, there is but one creed: Chaos shall reign."
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c9f1fc97-00c0-492b-a4a3-b179afc2f95d.jpg?1783920953"
    }
}
