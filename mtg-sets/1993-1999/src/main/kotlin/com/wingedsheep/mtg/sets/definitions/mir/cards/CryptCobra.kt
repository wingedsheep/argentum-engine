package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CryptCobra = card("Crypt Cobra") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Snake"
    power = 3
    toughness = 3
    oracleText = "Whenever this creature attacks and isn't blocked, defending player gets a poison counter. (A " +
        "player with ten or more poison counters loses the game.)"

    triggeredAbility {
        trigger = Triggers.self.attacksAndIsntBlocked()
        effect = Effects.AddCounters(CounterType.POISON, 1, EffectTarget.PlayerRef(Player.DefendingPlayer))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "114"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f7bcd36-13e2-4ac7-a449-246cecb3fc0f.jpg?1783947095"
        ruling("2013-04-15", "An ability that triggers when something “attacks and isn’t blocked” triggers in the declare blockers step after blockers are declared if (1) that creature is attacking and (2) no creatures are declared to block it. It will trigger even if that creature was put onto the battlefield attacking rather than having been declared as an attacker in the declare attackers step.")
        ruling("2004-10-04", "The player gets a poison counter as a triggered ability on not blocking the Cobra. Killing the Cobra after declaring blockers or preventing its damage will not prevent the poison counter.")
    }
}
