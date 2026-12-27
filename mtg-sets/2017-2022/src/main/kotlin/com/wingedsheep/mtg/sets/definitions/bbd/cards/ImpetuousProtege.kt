package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.partnerWith
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ImpetuousProtege = card("Impetuous Protege") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Warrior"
    power = 0
    toughness = 4
    oracleText = "Partner with Proud Mentor (When this creature enters, target player may put Proud Mentor into their hand from their library, then shuffle.)\n" +
        "Whenever this creature attacks, it gets +X/+0 until end of turn, where X is the greatest power among tapped creatures your opponents control."

    partnerWith("Proud Mentor")

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ModifyStats(
            DynamicAmounts.nonNegative(
                DynamicAmounts.battlefield(Player.EachOpponent, GameObjectFilter.Creature.tapped()).maxPower()
            ),
            DynamicAmounts.fixed(0),
            EffectTarget.Self
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "19"
        artist = "Jakub Kasper"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d83064ae-a4ce-445d-9cb3-a7ae9270cca9.jpg?1783934872"
        ruling("2018-06-08", "A nonlegendary creature can’t be your commander, even if it has a “partner with” ability.")
        ruling("2018-06-08", "The value of X is determined only as Impetuous Protege’s last ability resolves. Once that happens, the value of X won’t change later in the turn even if the greatest power among your opponents’ tapped creatures changes.")
        ruling("2018-06-08", "“Partner with [name]” represents two abilities. The first is a triggered ability: “When this permanent enters the battlefield, target player may search their library for a card named [name], reveal it, put it into their hand, then shuffle their library.”")
        ruling("2018-06-08", "Note that the target player searches their library (which may be affected by effects such as that of Stranglehold) and that the card they find is revealed, even though these words aren’t included in the ability’s reminder text.")
        ruling("2018-06-08", "If the greatest power among tapped creatures your opponents control is negative, X is considered to be 0. The same is true if your opponents control no tapped creatures.")
    }
}
