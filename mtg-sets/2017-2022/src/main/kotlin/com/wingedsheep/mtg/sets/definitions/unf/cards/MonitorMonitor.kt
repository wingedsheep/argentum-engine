package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.DieAdjustment
import com.wingedsheep.sdk.scripting.ModifyDieRoll

val MonitorMonitor = card("Monitor Monitor") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Employee"
    power = 2
    toughness = 5
    oracleText = "When this creature enters, open an Attraction. (Put the top card of your Attraction deck onto the battlefield.)\n" +
        "Once each turn, you may pay {1} to reroll one or more dice you rolled."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.OpenAttraction()
    }

    staticAbility {
        ability = ModifyDieRoll(DieAdjustment.REROLL, cost = Costs.Mana("{1}"), onceEachTurn = true)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "52"
        artist = "Igor Grechanyi"
        flavorText = "Nine fires, a hull breach, and a Quafloovian meganibbler escaped from the petting zoo. Things were suspiciously quiet."
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d2e042a9-0321-4092-8512-ee1d93f3a5f4.jpg?1783920593"
        ruling("2022-10-07", "If you roll multiple dice at the same time, paying {1} will let you reroll any number of those dice. You don’t have to pay {1} per die.")
        ruling("2022-10-07", "If you control multiple Monitor Monitors, you may use each of them once each turn. You may use multiple Monitor Monitors on the same die roll if you wish.")
        ruling("2022-10-07", "You decide whether to use Monitor Monitor’s ability right after you monitor the result of the die roll. You can’t wait and use it to reroll that die later.")
        ruling("2022-10-07", "You can use Monitor Monitor’s reroll ability on any die roll, including a roll of the planar die in a Planechase game.")
    }
}
