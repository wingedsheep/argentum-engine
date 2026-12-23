package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DazzlingBeauty = card("Dazzling Beauty") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Cast this spell only during the declare blockers step.\n" +
        "Target unblocked attacking creature becomes blocked. (This spell works on creatures that can't be " +
        "blocked.)\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        castOnlyIf(Conditions.IsInStep(Step.DECLARE_BLOCKERS, yoursOnly = false))
        val attacker = target(TargetFilter.AttackingCreature.unblocked())
        effect = Effects.BecomeBlocked(attacker) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "8"
        artist = "Harold McNeill"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad0ece98-5506-4a18-b900-8d1a6cd87385.jpg?1783947124"
        ruling("2004-10-04", "Is not very useful against Trample creatures since Trample damage comes through as if a zero toughness creature blocked the Trampler.")
        ruling("2004-10-04", "Works on creatures that can’t be blocked and on creatures that have special blocking requirements.")
    }
}
