package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender

val GoblinTraprunner = card("Goblin Traprunner") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 4
    toughness = 2
    oracleText = "Whenever this creature attacks, flip three coins. For each flip you win, create a 1/1 red Goblin creature token that's tapped and attacking."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.FlipCoins(3, storeHeadsAs = "wins", hasWinner = true) then
            Effects.CreateToken(
                count = DynamicAmounts.storedNumber("wins"),
                power = 1, toughness = 1, colors = setOf(Color.RED), creatureTypes = setOf("Goblin"),
                tapped = true, attacking = true, attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES,
                imageUri = "https://cards.scryfall.io/normal/front/4/1/41268b47-df00-41db-92d7-991c7945e4c6.jpg?1783926590"
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "130"
        artist = "Craig J Spearing"
        flavorText = "The best traprunners know exactly where to step. The others . . . do their best."
        imageUri = "https://cards.scryfall.io/normal/front/3/6/36f0fd37-eb34-418d-b136-03d816c93034.jpg?1783926844"
    }
}
