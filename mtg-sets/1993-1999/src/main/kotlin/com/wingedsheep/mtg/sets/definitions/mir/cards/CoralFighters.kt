package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val CoralFighters = card("Coral Fighters") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Soldier"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature attacks and isn't blocked, look at the top card of defending player's " +
        "library. You may put that card on the bottom of that player's library."

    triggeredAbility {
        trigger = Triggers.self.attacksAndIsntBlocked()
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(1), Player.DefendingPlayer))
            val bottom = chooseUpTo(1, top, prompt = "Put this card on the bottom of defending player's library?")
            toLibraryBottom(bottom, Player.DefendingPlayer)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "59"
        artist = "Steve Luke"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/08f9dfa0-bdb3-4419-ae4b-cc394552af74.jpg?1783947112"
        ruling("2013-04-15", "An ability that triggers when something “attacks and isn’t blocked” triggers in the declare blockers step after blockers are declared if (1) that creature is attacking and (2) no creatures are declared to block it. It will trigger even if that creature was put onto the battlefield attacking rather than having been declared as an attacker in the declare attackers step.")
    }
}
