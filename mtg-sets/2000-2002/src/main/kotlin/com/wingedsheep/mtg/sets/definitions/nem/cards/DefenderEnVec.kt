package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val DefenderEnVec = card("Defender en-Vec") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 2
    toughness = 4
    oracleText = "Fading 4 (This creature enters with four fade counters on it. At the beginning of your upkeep, " +
        "remove a fade counter from it. If you can't, sacrifice it.)\n" +
        "Remove a fade counter from this creature: Prevent the next 2 damage that would be dealt to any " +
        "target this turn."

    keywordAbility(KeywordAbility.fading(4))

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.FADE)
        val t = target(Targets.Any)
        effect = Effects.PreventDamage(target = t, amount = DynamicAmounts.fixed(2))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "5"
        artist = "Bradley Williams"
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e7b224b7-d5f7-4515-beca-523f305ee3b8.jpg?1783945843"
    }
}
