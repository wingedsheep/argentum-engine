package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HotelOfFears = card("Hotel of Fears") {
    colorIdentity = ""
    typeLine = "Plane — Spacecraft"
    oracleText = "At the beginning of your upkeep, exile the top card of your library. You lose life equal to its mana value. You may play that card this turn.\nPraise Him — Whenever chaos ensues, choose a color. Put X +1/+1 counters on target creature you control, where X is your devotion to that color. Then sacrifice another creature. (Your devotion to a color is the number of mana symbols of that color in the mana costs of permanents you control.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val card = gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(1)))
            exile(card)
            run(Effects.LoseLife(DynamicAmounts.manaValueOf(card), EffectTarget.Controller))
            run(Effects.GrantMayPlayFromExile(card))
        }
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.ChooseColorThen(
            Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.devotionToChosenColor(), creature)
        ) then Effects.SacrificeOwn(GameObjectFilter.Creature.otherThan(creature))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "584"
        artist = "Slawomir Maniak"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b164271-6438-4135-b7a9-8573c3921052.jpg?1783914469"
    }
}
