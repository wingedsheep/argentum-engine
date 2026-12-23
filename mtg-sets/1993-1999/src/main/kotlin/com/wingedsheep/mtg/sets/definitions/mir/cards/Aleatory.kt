package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Aleatory = card("Aleatory") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Cast this spell only during combat after blockers are declared.\n" +
        "Flip a coin. If you win the flip, target creature gets +1/+1 until end of turn.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val creature = target(TargetFilter.Creature)
        castOnlyIf(Conditions.IsInStep(
            Step.DECLARE_BLOCKERS, Step.FIRST_STRIKE_COMBAT_DAMAGE, Step.COMBAT_DAMAGE, Step.END_COMBAT,
            yoursOnly = false
        ))
        effect = Effects.FlipCoin(
            wonEffect = Effects.ModifyStats(1, 1, creature)
        ) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "155"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/7/3/7380af0a-8a8f-44fd-9456-14a68a2830d3.jpg?1783947086"
        ruling("2013-09-20", "If a turn has multiple combat phases, this spell can be cast during any of them as long as it’s after the beginning of that phase’s Declare Blockers Step.")
        ruling("2004-10-04", "You pick the target on announcement and flip the coin on resolution.")
    }
}
