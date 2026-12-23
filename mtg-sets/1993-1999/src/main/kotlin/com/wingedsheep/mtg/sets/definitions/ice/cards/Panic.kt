package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Panic = card("Panic") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Cast this spell only during combat before blockers are declared.\n" +
        "Target creature can't block this turn.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        castOnlyIf(Conditions.IsInStep(Step.BEGIN_COMBAT, Step.DECLARE_ATTACKERS, yoursOnly = false))
        val creature = target(TargetFilter.Creature)
        effect = Effects.CantBlock(creature) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "212"
        artist = "Mike Kimble"
        flavorText = "\"If you'd been there, you would've run from that deer, too!\"\n—Jaya Ballard, Task Mage"
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a9ab85ac-311c-4e36-943a-817e43a3c8a8.jpg?1783947484"
        ruling("2013-09-20", "If a turn has multiple combat phases, this spell can be cast during any of them as long as it’s before the beginning of that phase’s Declare Blockers Step.")
    }
}
