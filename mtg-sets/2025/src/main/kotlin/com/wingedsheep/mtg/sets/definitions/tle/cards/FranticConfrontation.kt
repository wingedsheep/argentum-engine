package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FranticConfrontation = card("Frantic Confrontation") {
    manaCost = "{X}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Target creature you control gets +X/+0 and gains first strike and trample until end of turn."

    val x = DynamicAmounts.xValue()

    spell {
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.ModifyStats(x, DynamicAmounts.fixed(0), t) then
            Effects.GrantKeyword(Keyword.FIRST_STRIKE, t) then
            Effects.GrantKeyword(Keyword.TRAMPLE, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "117"
        artist = "VEN"
        flavorText = "\"Enemies and traitors, all working together...\"\n—Azula"
        imageUri = "https://cards.scryfall.io/normal/front/7/2/725bc6de-140e-4b28-a781-daf17c465a53.jpg?1783904822"
    }
}
