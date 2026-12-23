package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Burnout = card("Burnout") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Counter target instant spell if it's blue.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val instant = target(TargetFilter.InstantSpellOnStack)
        effect = Effects.If(
            condition = Conditions.TargetMatchesFilter(GameObjectFilter.Any.withColor(Color.BLUE), instant),
            then = Effects.CounterSpell()
        ) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "68"
        artist = "Mike Raabe"
        flavorText = "\"GOTCHA!\"\n—Jaya Ballard, Task Mage"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a8f5a18-e490-4010-ac1c-c74a5f2dcbda.jpg?1783947179"
        ruling("2008-10-01", "You may target any instant spell with Burnout. If it’s blue at the time Burnout resolves, that spell will be countered and you’ll draw a card at the beginning of the next turn’s upkeep. If it’s not blue at the time Burnout resolves, that spell won’t be countered, but you’ll still draw a card at the beginning of the next turn’s upkeep.")
    }
}
