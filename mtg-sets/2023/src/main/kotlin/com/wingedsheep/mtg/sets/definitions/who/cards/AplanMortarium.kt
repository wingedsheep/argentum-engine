package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.RemoveCardType
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AplanMortarium = card("Aplan Mortarium") {
    colorIdentity = ""
    typeLine = "Plane — Alfava Metraxis"
    oracleText = "Byzantium Radiation — At the beginning of your upkeep, put an exposure counter on Aplan Mortarium. Then you lose life equal to the number of exposure counters on it.\nWhenever chaos ensues, create two 2/2 black Alien Angel artifact creature tokens with first strike, vigilance, and \"Whenever an opponent casts a creature spell, this token isn't a creature until end of turn.\""

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.EXPOSURE, 1, EffectTarget.Self) then
            Effects.LoseLife(DynamicAmounts.countersOnSelf(CounterType.EXPOSURE), EffectTarget.Controller)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 2,
            creatureTypes = setOf("Alien", "Angel"),
            colors = setOf(Color.BLACK),
            keywords = setOf(Keyword.FIRST_STRIKE, Keyword.VIGILANCE),
            artifactToken = true,
            triggeredAbilities = listOf(TriggeredAbility.create(
                trigger = Triggers.anOpponent.casts(GameObjectFilter.Creature),
                effect = Effects.GrantStaticAbility(
                    RemoveCardType("CREATURE", GroupFilter.source()), EffectTarget.Self, gainsAbility = false
                )
            )),
            imageUri = "https://cards.scryfall.io/normal/front/d/9/d928b9e7-2b21-4fd3-bb33-d69c0e91b415.jpg?1783914704"
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "568"
        artist = "Helge C. Balzer"
        imageUri = "https://cards.scryfall.io/normal/front/8/5/855978a6-c81c-4e5e-a34f-41a54fef0c10.jpg?1783914485"
        ruling("2023-10-13", "As the triggered ability of the Alien Angel token resolves, it continues to be an artifact but will stop being both an Alien and an Angel until it becomes a creature again.")
        ruling("2023-10-13", "If an opponent casts a creature spell with flash while the token is attacking or blocking, the token is removed from combat because it stops being a creature. However, any creatures that it was blocking are still considered blocked.")
    }
}
