package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SwampMosquito = card("Swamp Mosquito") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Insect"
    power = 0
    toughness = 1
    oracleText = "Flying\n" +
        "Whenever this creature attacks and isn't blocked, defending player gets a poison counter. (A " +
        "player with ten or more poison counters loses the game.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacksAndIsntBlocked()
        effect = Effects.AddCounters(CounterType.POISON, 1, EffectTarget.PlayerRef(Player.DefendingPlayer))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "63a"
        artist = "Nicola Leonard"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/21961b79-637a-4aa5-89b5-4e6e9f60d4d1.jpg?1783947183"
        ruling("2013-04-15", "An ability that triggers when something “attacks and isn’t blocked” triggers in the declare blockers step after blockers are declared if (1) that creature is attacking and (2) no creatures are declared to block it. It will trigger even if that creature was put onto the battlefield attacking rather than having been declared as an attacker in the declare attackers step.")
        ruling("2004-10-04", "Triggers immediately after blocking is declared if at that time no blockers are assigned to it.")
    }
}
