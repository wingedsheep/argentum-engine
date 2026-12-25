package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CopyExceptions

val FleshDuplicate = card("Flesh Duplicate") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shapeshifter Rebel"
    power = 0
    toughness = 0
    oracleText = "You may have this creature enter as a copy of any creature on the battlefield, except it has " +
        "vanishing 3 if that creature doesn't have vanishing. (A permanent with vanishing 3 enters with " +
        "three time counters on it. At the beginning of your upkeep, remove a time counter from it. When " +
        "the last is removed, sacrifice it.)"

    replacementEffect(EntersAsCopy(
        exceptions = CopyExceptions(
            numericKeywordsIfAbsent = listOf(KeywordAbility.Numeric(Keyword.VANISHING, 3))
        )
    ))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Kekai Kotaki"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/512e9bd2-77b9-4c1c-8d30-e6249dbd930e.jpg?1783914670"
    }
}
