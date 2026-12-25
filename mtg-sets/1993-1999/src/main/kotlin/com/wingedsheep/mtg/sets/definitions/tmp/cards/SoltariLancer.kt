package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SoltariLancer = card("Soltari Lancer") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Soltari Knight"
    power = 2
    toughness = 2
    oracleText = "Shadow (This creature can block or be blocked by only creatures with shadow.)\n" +
        "This creature has first strike as long as it's attacking."

    keywords(Keyword.SHADOW)

    staticAbility {
        condition = Conditions.SourceIsAttacking
        ability = GrantKeyword(Keyword.FIRST_STRIKE, GroupFilter.source())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "44"
        artist = "Matthew D. Wilson"
        flavorText = "\"In times of war the victors rarely save their best for last.\"\n—Gerrard of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab4b6c91-dd07-4d39-bd36-6fbf28e7698e.jpg?1783946661"
        ruling("2021-03-19", "Once a creature has been blocked, that creature remains blocked and will deal and be dealt combat damage even if it gains or loses shadow or if the blocking creature gains or loses shadow.")
        ruling("2021-03-19", "If an attacking creature has multiple evasion abilities, such as shadow and flying, a creature can block it only if that creature satisfies all of the appropriate evasion abilities.")
        ruling("2021-03-19", "Multiple instances of shadow on the same creature are redundant.")
        ruling("2008-04-01", "For a time, the ability that granted it first strike was a triggered ability. It has been restored to a static ability that applies continuously while the Lancer is attacking. There is never a time when the Lancer is attacking but doesn't have first strike.")
    }
}
