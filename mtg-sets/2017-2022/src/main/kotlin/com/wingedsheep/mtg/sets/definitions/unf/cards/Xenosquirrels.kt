package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.DieAdjustment
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.ModifyDieRoll

val Xenosquirrels = card("Xenosquirrels") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Alien Squirrel"
    power = 0
    toughness = 0
    oracleText = "This creature enters with two +1/+1 counters on it.\n" +
        "After you roll a die, you may remove a +1/+1 counter from this creature. If you do, increase or decrease the result by 1."

    replacementEffect(EntersWithCounters(count = 2, selfOnly = true))

    staticAbility {
        ability = ModifyDieRoll(
            DieAdjustment.SHIFT, cost = Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "96"
        artist = "April Prime"
        flavorText = "\"Hey Glaxxar, did you remember to seal the vents on the seat belt control module?\"\n—Truss, chief engineer"
        imageUri = "https://cards.scryfall.io/normal/front/1/7/17fc45cb-0bf5-423d-adeb-112b24c4d57f.jpg?1783920573"
        ruling("2022-10-07", "You can change a result to something normally not possible on the die in question, such as a 0 or a 7 on a six-sided die.")
        ruling("2022-10-07", "If you roll the planar die in a Planechase game, you can remove a +1/+1 counter from Xenosquirrels, but you can’t alter the result of the roll.")
    }
}
