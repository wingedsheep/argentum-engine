package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val JoltingMerfolk = card("Jolting Merfolk") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk"
    power = 2
    toughness = 2
    oracleText = "Fading 4 (This creature enters with four fade counters on it. At the beginning of your upkeep, " +
        "remove a fade counter from it. If you can't, sacrifice it.)\n" +
        "Remove a fade counter from this creature: Tap target creature."

    keywordAbility(KeywordAbility.fading(4))

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.FADE)
        val t = target(TargetFilter.Creature)
        effect = Effects.Tap(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "34"
        artist = "Glen Angus"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b4d1c74-8b73-445c-b226-349c57a972f6.jpg?1783945835"
    }
}
