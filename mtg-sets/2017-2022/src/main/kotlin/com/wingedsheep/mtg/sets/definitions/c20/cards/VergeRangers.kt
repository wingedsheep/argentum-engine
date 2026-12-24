package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.LookAtTopOfLibrary
import com.wingedsheep.sdk.scripting.PlayLandsAndCastFilteredFromTopOfLibrary
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val VergeRangers = card("Verge Rangers") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Scout Ranger"
    power = 3
    toughness = 3
    oracleText = "First strike\n" +
        "You may look at the top card of your library any time.\n" +
        "As long as an opponent controls more lands than you, you may play lands from the top of your " +
        "library. (You can play a land this way only if you have an available land play remaining.)"

    keywords(Keyword.FIRST_STRIKE)

    staticAbility {
        ability = LookAtTopOfLibrary()
    }

    staticAbility {
        ability = PlayLandsAndCastFilteredFromTopOfLibrary(spellFilter = null)
        condition = Conditions.CompareAmounts(
            DynamicAmounts.greatestControlledBySinglePlayer(GameObjectFilter.Land, Player.EachOpponent),
            ComparisonOperator.GT,
            DynamicAmounts.landsYouControl(),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Livia Prima"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/071bee6a-21ed-4776-ad78-2cc8ef5ab959.jpg?1783931223"
        ruling("2020-04-17", "Verge Rangers doesn't allow you to play additional lands.")
        ruling("2020-04-17", "Verge Rangers lets you look at the top card of your library whenever you want (with one restriction; see below), even if you don't have priority. This action doesn't use the stack. Knowing what that card is becomes part of the information you have access to, just like you can look at the cards in your hand.")
        ruling("2020-04-17", "If the top card of your library changes while you're casting a spell, playing a land, or activating an ability, you can't look at the new top card until you finish doing so. This means that if you play a land from the top of your library and it has a replacement effect that requires you to make a decision (such as that of Temple Garden), you must make that decision without knowing the next card of your library.")
    }
}
