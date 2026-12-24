package com.wingedsheep.mtg.sets.definitions.tdc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CalderaPyremaw = card("Caldera Pyremaw") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever you cast an instant or sorcery spell, put a +1/+1 counter on this creature. Then this " +
        "creature deals damage equal to its power to target opponent."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery)
        val t = target(Targets.Opponent)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then
            Effects.DealDamage(DynamicAmounts.sourcePower(), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "33"
        artist = "Johann Bodin"
        flavorText = "It's the reason monks gave up on mapping Qadat."
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f5fab7a4-3612-4b79-b2f5-8a1e52ebe409.jpg?1783907175"
        ruling("2025-04-04", "If Caldera Pyremaw leaves the battlefield in response to its ability, use its power the last time it existed on the battlefield to determine how much damage it deals as its ability resolves.")
    }
}
