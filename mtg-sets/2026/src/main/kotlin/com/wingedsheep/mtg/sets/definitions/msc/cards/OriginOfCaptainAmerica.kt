package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OriginOfCaptainAmerica = card("Origin of Captain America") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I — Put a +1/+1 counter on target creature you control. It gains first strike and vigilance until " +
        "end of turn.\n" +
        "II — Create a colorless Equipment artifact token named Sturdy Shield with \"Equipped creature gets " +
        "+1/+2\" and equip {2}.\n" +
        "III — Tap up to one target creature and put a stun counter on it."

    sagaChapter(1) {
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t) then
            Effects.GrantKeyword(Keyword.FIRST_STRIKE, t) then
            Effects.GrantKeyword(Keyword.VIGILANCE, t)
    }

    sagaChapter(2) {
        effect = Effects.CreatePredefinedToken("Sturdy Shield")
    }

    sagaChapter(3) {
        val t = target(TargetFilter.Creature, optional = true)
        effect = Effects.Tap(t) then Effects.AddCounters(CounterType.STUN, 1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "605"
        artist = "Serena Malyon"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/649ac84b-be8e-4f00-9603-815ee2b11d00.jpg?1784182914"
    }
}
