package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DeadlyDesigns = card("Deadly Designs") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "{2}: Put a plot counter on this enchantment. Any player may activate this ability.\n" +
        "When there are five or more plot counters on this enchantment, sacrifice it. If you do, destroy up to two target creatures."

    activatedAbility {
        cost = Costs.Mana("{2}")
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
        effect = Effects.AddCounters(CounterType.PLOT, 1, EffectTarget.Self)
    }

    stateTriggeredAbility {
        condition = Conditions.SourceCounterCountAtLeast(CounterType.PLOT, 5)
        targets(TargetFilter.Creature, count = 2, optional = true)
        effect = Effects.IfYouDo(
            Effects.SacrificeTarget(EffectTarget.Self),
            Effects.Pipeline { destroy(gather(CardSource.ChosenTargets)) },
            successCriterion = SuccessCriterion.PermanentsSacrificed
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "42"
        artist = "Jama Jurabaev"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/879ed5df-626f-48c7-ba77-7ebbc2ef4721.jpg?1783937357"
        ruling("2018-03-16", "If the player who controlled Deadly Designs as its last ability triggered doesn't control it as that ability resolves, Deadly Designs won't be sacrificed. The same is true if each of the ability's targets are all illegal by the time the ability resolves. However, if it's still on the battlefield and has five or more plot counters on it, its last ability will immediately trigger again.")
        ruling("2018-03-16", "You must sacrifice Deadly Designs as its last ability resolves. However, you can choose zero creatures as targets if you want.")
        ruling("2018-03-16", "You control the last ability of Deadly Designs, no matter who activated the ability to give it its fifth plot counter.")
    }
}
