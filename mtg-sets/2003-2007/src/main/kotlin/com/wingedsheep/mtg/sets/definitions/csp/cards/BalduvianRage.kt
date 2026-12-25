package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BalduvianRage = card("Balduvian Rage") {
    manaCost = "{X}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Target attacking creature gets +X/+0 until end of turn.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val attacker = target(TargetFilter.AttackingCreature)
        effect = Effects.ModifyStats(DynamicAmounts.xValue(), DynamicAmounts.fixed(0), attacker) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "76"
        artist = "John Matson"
        flavorText = "\"Let your heartbeat be the thunder in the valley. Let your swords be the lightning on the peaks.\"\n—Lothar Lovisason, Balduvian chieftain"
        imageUri = "https://cards.scryfall.io/normal/front/6/7/6716c980-bd89-4297-a843-9c3e18178b47.jpg?1783943343"
        ruling("2020-08-07", "If the target creature is an illegal target by the time Balduvian Rage tries to resolve, the spell won't resolve. You won't draw a card next turn.")
    }
}
