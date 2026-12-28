package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.DieAdjustment
import com.wingedsheep.sdk.scripting.ModifyDieRoll

val NightShiftOfTheLivingDead = card("Night Shift of the Living Dead") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "After you roll a die, you may pay 1 life. If you do, increase or decrease the result by 1. Do this only once each turn.\n" +
        "Whenever you roll a 6, create a 2/2 black Zombie Employee creature token."

    staticAbility {
        ability = ModifyDieRoll(DieAdjustment.SHIFT, cost = Costs.PayLife(1), onceEachTurn = true)
    }

    triggeredAbility {
        trigger = Triggers.you.rollsDie(minimumResult = 6, maximumResult = 6)
        effect = Effects.CreateToken(
            power = 2, toughness = 2, colors = setOf(Color.BLACK),
            creatureTypes = setOf("Zombie", "Employee")
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "81"
        artist = "Sebastian Giacobino"
        flavorText = "At the Astrotorium, even the dead make a living wage."
        imageUri = "https://cards.scryfall.io/normal/front/0/5/05ccea2d-5cde-4c30-a498-66199cbc90a2.jpg?1783920579"
        ruling("2022-10-07", "If you roll the planar die in a Planechase game, you can pay 1 life, but you can’t alter the result of the roll. This would still “use up” the ability for the turn.")
        ruling("2022-10-07", "The first ability can affect only one die, even if you roll multiple dice at the same time. However, you do get to see all the results before deciding whether to use it, and if so, which result to shift.")
    }
}
