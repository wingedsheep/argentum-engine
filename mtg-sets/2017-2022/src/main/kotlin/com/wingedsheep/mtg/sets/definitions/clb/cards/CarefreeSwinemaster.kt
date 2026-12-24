package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender

val CarefreeSwinemaster = card("Carefree Swinemaster") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Gnome Ranger"
    power = 1
    toughness = 4
    oracleText = "Whenever this creature attacks, you may pay {1}{G}. If you do, create a 2/2 green Boar creature " +
        "token that's tapped and attacking."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.MayPay(ManaCost.parse("{1}{G}"), Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Boar"),
            colors = setOf(Color.GREEN),
            tapped = true, attacking = true, attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES,
            imageUri = "https://cards.scryfall.io/normal/front/a/f/afb796a0-4eb0-4fc5-bf84-92a71bec4466.jpg?1783922319"
        ))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "219"
        artist = "Michal Ivan"
        flavorText = "\"C'mon, Boodigan, let's go see what kind of treasure this place has!\""
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad8d2b97-72b9-4bde-ad31-fd9562512d30.jpg?1783922721"
        ruling("2022-06-10", "You choose which player or planeswalker is being attacked by the Boar token as it enters the battlefield. It doesn't have to be the same player or planeswalker that Carefree Swinemaster is attacking.")
        ruling("2022-06-10", "Although the token created is an attacking creature, it was never declared as an attacking creature. This means that abilities that trigger whenever a creature attacks won't trigger when it enters the battlefield attacking.")
        ruling("2022-06-10", "While resolving Carefree Swinemaster's triggered ability, you can't pay the cost multiple times to create more than one token.")
    }
}
