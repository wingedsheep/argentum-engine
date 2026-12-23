package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SoulRend = card("Soul Rend") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Destroy target creature if it's white. A creature destroyed this way can't be regenerated.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.If(
            Conditions.TargetMatchesFilter(GameObjectFilter.Any.withColor(Color.WHITE), t),
            Effects.Destroy(t, noRegenerate = true)
        ) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "144"
        artist = "Jeff Miracola"
        flavorText = "\"Since I cannot stop death, I choose to stop life.\"\n—Kaervek"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7fa084e1-05c2-4691-b9fe-3e3c717e5c9d.jpg?1783947086"
        ruling("2004-10-04", "Only checks the color of the creature on resolution.")
    }
}
