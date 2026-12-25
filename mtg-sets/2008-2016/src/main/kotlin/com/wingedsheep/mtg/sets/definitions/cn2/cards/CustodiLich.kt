package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val CustodiLich = card("Custodi Lich") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Cleric"
    power = 4
    toughness = 2
    oracleText = "When this creature enters, you become the monarch.\n" +
        "Whenever you become the monarch, target player sacrifices a creature of their choice."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.BecomeMonarch()
    }

    triggeredAbility {
        trigger = Triggers.you.becomesTheMonarch()
        val t = target(Targets.Player)
        effect = Effects.Sacrifice(GameObjectFilter.Creature, 1, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Bastien L. Deharme"
        flavorText = "\"Keeping order is a task too important to relinquish in death.\"\n—Abrado, Custodi priest"
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c4306e0-afdb-4911-9dae-7ea7e6ad9a0a.jpg?1783937354"
        ruling("2016-08-23", "Abilities that trigger whenever you “become the monarch” trigger only if you aren't already the monarch. For example, if you are already the monarch as Custodi Lich enters the battlefield, its last ability won't trigger.")
        ruling("2016-08-23", "The game starts with no monarch. Once an effect makes one player the monarch, the game will have exactly one monarch from that point forward.")
        ruling("2016-08-23", "If the triggered ability that causes the monarch to draw a card goes on the stack, and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
        ruling("2016-08-23", "Being the monarch carries two inherent triggered abilities. “At the beginning of the monarch's end step, that player draws a card” and “Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.”")
    }
}
