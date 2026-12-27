package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SpinehornMinotaur = card("Spinehorn Minotaur") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Minotaur Berserker"
    power = 2
    toughness = 3
    oracleText = "As long as you've drawn two or more cards this turn, this creature has double strike."

    staticAbility {
        condition = Conditions.CompareAmounts(DynamicAmounts.cardsDrawnThisTurn(), ComparisonOperator.GTE, 2)
        ability = GrantKeyword(Keyword.DOUBLE_STRIKE, GroupFilter.source())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "147"
        artist = "Jesper Ejsing"
        flavorText = "\"If you think twice, I'll cut twice.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/6/86b9479d-7b6a-40c8-94ea-fdf0ec980b42.jpg?1783933106"
        ruling("2019-06-14", "If a spell or ability causes you to put cards into your hand without specifically using the word “draw,” Spinehorn Minotaur’s effect doesn’t count them.")
        ruling("2019-06-14", "If Spinehorn Minotaur gains double strike only after combat damage has already been dealt (most likely because another creature’s ability caused you to draw a card when it dealt combat damage), Spinehorn Minotaur will deal only normal combat damage.")
        ruling("2019-06-14", "Spinehorn Minotaur’s effect applies even if you drew two or more cards only before Spinehorn Minotaur entered the battlefield.")
    }
}
