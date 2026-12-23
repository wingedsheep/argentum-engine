package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FeveredStrength = card("Fevered Strength") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Target creature gets +2/+0 until end of turn.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(2, 0, creature) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "50a"
        artist = "Brian Snõddy"
        flavorText = "\"The burst of strength brought on by this plague should not be mistaken for a sign of renewed health.\"\n—Kolbjörn, High Honored Druid"
        imageUri = "https://cards.scryfall.io/normal/front/1/3/13e53d6c-67f5-4d74-8205-6325c75d1d07.jpg?1783947188"
    }
}
