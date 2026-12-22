package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SpiritOfTheNight = card("Spirit of the Night") {
    manaCost = "{6}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Demon Spirit"
    power = 6
    toughness = 5
    oracleText = "Flying, trample, haste, protection from black\n" +
        "Spirit of the Night has first strike as long as it's attacking."

    keywords(Keyword.FLYING, Keyword.TRAMPLE, Keyword.HASTE)
    keywordAbility(KeywordAbility.Protection(ProtectionScope.Color(Color.BLACK)))

    staticAbility {
        ability = GrantKeyword(Keyword.FIRST_STRIKE, GroupFilter.source())
        condition = Conditions.SourceIsAttacking
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "146"
        artist = "Cliff Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/845c4b06-090f-4217-acb2-8900b7dab37c.jpg?1783947085"
    }
}
