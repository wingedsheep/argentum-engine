package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ParallaxWave = card("Parallax Wave") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Fading 5 (This enchantment enters with five fade counters on it. At the beginning of your " +
        "upkeep, remove a fade counter from it. If you can't, sacrifice it.)\n" +
        "Remove a fade counter from this enchantment: Exile target creature.\n" +
        "When this enchantment leaves the battlefield, each player returns to the battlefield all cards " +
        "they own exiled with it."

    keywordAbility(KeywordAbility.fading(5))

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.FADE,
            count = 5,
            selfOnly = true
        )
    )

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.If(
            condition = Conditions.SourceHasCounter(CounterType.FADE),
            then = Effects.RemoveCounters(CounterType.FADE, 1, EffectTarget.Self),
            otherwise = Effects.SacrificeTarget(EffectTarget.Self)
        )
        description = "At the beginning of your upkeep, remove a fade counter from this enchantment. " +
            "If you can't, sacrifice it."
    }

    activatedAbility {
        val creature = target(TargetFilter.Creature)
        cost = Costs.RemoveCounterFromSelf(CounterType.FADE)
        effect = Effects.ExileLinkedToSource(creature)
        description = "Remove a fade counter from this enchantment: Exile target creature."
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ReturnLinkedExileUnderOwnersControl()
        description = "When this enchantment leaves the battlefield, each player returns to the battlefield " +
            "all cards they own exiled with it."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/cef789e8-e4cc-4f61-bc15-debc2487777f.jpg?1783945841"
    }
}
