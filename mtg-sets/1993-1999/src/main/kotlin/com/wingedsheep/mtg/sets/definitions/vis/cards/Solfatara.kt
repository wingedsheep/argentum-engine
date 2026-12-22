package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming

val Solfatara = card("Solfatara") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Target player can't play lands this turn.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val player = target(Targets.Player)
        effect = Effects.CantPlayLandsThisTurn(player) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "93"
        artist = "Omaha Pérez"
        flavorText = "\"A burst of hot air tossed the moon into the air, and the moon liked it up there so much it never needed the ground again.\"\n—Azeworai, \"Glitter Moon\""
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c5d4bd6f-b019-4594-aa41-138fa58ba529.jpg?1783946986"
        ruling("2004-10-04", "Prevents all land playing that turn, not just one land.")
        ruling("2004-10-04", "Does not prevent effects from putting a land onto the battlefield.")
    }
}
