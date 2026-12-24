package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val TomParisRiskTaker = card("Tom Paris, Risk-Taker") {
    manaCost = "{4}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Human Pilot"
    power = 4
    toughness = 4
    oracleText = "Seek out — Whenever you draw your second card each turn, creatures you control gain flying, " +
        "double strike, vigilance, and haste until end of turn."

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        effect = Patterns.Group.grantKeywordToAll(Keyword.FLYING, GroupFilter.AllCreaturesYouControl) then
            Patterns.Group.grantKeywordToAll(Keyword.DOUBLE_STRIKE, GroupFilter.AllCreaturesYouControl) then
            Patterns.Group.grantKeywordToAll(Keyword.VIGILANCE, GroupFilter.AllCreaturesYouControl) then
            Patterns.Group.grantKeywordToAll(Keyword.HASTE, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "105"
        artist = "Borja Pindado"
        flavorText = "\"If you hear screams, consider that a request for a beam-out!\""
        imageUri = "https://cards.scryfall.io/normal/front/0/4/04ea9781-885c-479b-9b96-c08ba56a6438.jpg?1793111792"
        ruling("2026-10-07", "A permanent with a seek out ability doesn't need to have been under your control when the first card is drawn for its ability to trigger. As long as you control it when you draw your second card in a turn, that ability will trigger.")
    }
}
