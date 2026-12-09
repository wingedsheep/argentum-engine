package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Noggle Bandit
 * {1}{U/R}{U/R}
 * Creature — Noggle Rogue
 * 2/2
 * This creature can't be blocked except by creatures with defender.
 */
val NoggleBandit = card("Noggle Bandit") {
    manaCost = "{1}{U/R}{U/R}"
    colorIdentity = "UR"
    typeLine = "Creature — Noggle Rogue"
    power = 2
    toughness = 2
    oracleText = "This creature can't be blocked except by creatures with defender."

    staticAbility {
        ability = CantBeBlockedExceptBy(
            blockerFilter = GameObjectFilter.Creature.withKeyword(Keyword.DEFENDER)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "106"
        artist = "Thomas Denmark"
        flavorText = "Noggles believe that they were the first race ever to walk Shadowmoor. They don't " +
            "\"steal.\" They just take back what's rightfully theirs."
        imageUri = "https://cards.scryfall.io/normal/front/5/5/552c9c66-8023-41ef-8d4f-3b0dc30743f3.jpg"
    }
}
