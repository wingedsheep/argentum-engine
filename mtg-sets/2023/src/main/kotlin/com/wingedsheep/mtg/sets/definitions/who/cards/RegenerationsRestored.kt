package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RegenerationsRestored = card("Regenerations Restored") {
    manaCost = "{W}{U}"
    colorIdentity = "WU"
    typeLine = "Enchantment"
    oracleText = "Vanishing 12 (This enchantment enters with twelve time counters on it. At the beginning of your " +
        "upkeep, remove a time counter from it. When the last is removed, sacrifice it.)\n" +
        "Whenever one or more time counters are removed from this enchantment, scry 1 and you gain 1 life. " +
        "Then if this enchantment has no time counters on it, exile it. When you do, take an extra turn " +
        "after this one."

    keywordAbility(KeywordAbility.vanishing(12))

    triggeredAbility {
        trigger = Triggers.self.losesCounters(CounterType.TIME)
        effect = Effects.Scry(1) then Effects.GainLife(1) then Effects.If(
            Conditions.Not(Conditions.SourceCounterCountAtLeast(CounterType.TIME, 1)),
            Effects.ReflexiveTrigger(
                action = Effects.Exile(EffectTarget.Self), optional = false, reflexiveEffect = Effects.TakeExtraTurn()
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "151"
        artist = "Borja Pindado"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3f7c35e0-b304-4b24-a8a1-5ccc4bb2aad0.jpg?1783914627"
    }
}
