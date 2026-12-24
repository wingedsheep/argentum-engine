package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Ophidian = card("Ophidian") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Snake"
    power = 1
    toughness = 3
    oracleText = "Whenever this creature attacks and isn't blocked, you may draw a card. If you do, this creature " +
        "assigns no combat damage this turn."

    triggeredAbility {
        trigger = Triggers.self.attacksAndIsntBlocked()
        effect = Effects.May(
            Effects.DrawCards(1) then Effects.GrantKeyword(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE, EffectTarget.Self),
            prompt = "Draw a card instead of assigning combat damage this turn?"
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "45"
        artist = "Cliff Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0de0a010-76a7-460f-bb4e-a152c10c3bb7.jpg?1783946741"
        ruling("2013-04-15", "An ability that triggers when something “attacks and isn’t blocked” triggers in the declare blockers step after blockers are declared if (1) that creature is attacking and (2) no creatures are declared to block it. It will trigger even if that creature was put onto the battlefield attacking rather than having been declared as an attacker in the declare attackers step.")
    }
}
