package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.PlayerDesignation
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.conditions.PlayerHasDesignation
import com.wingedsheep.sdk.scripting.references.Player

val CrownHunterHireling = card("Crown-Hunter Hireling") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Ogre Mercenary"
    power = 4
    toughness = 4
    oracleText = "When this creature enters, you become the monarch.\n" +
        "This creature can't attack unless defending player is the monarch."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.BecomeMonarch()
    }

    staticAbility {
        ability = CantAttackUnless(PlayerHasDesignation(Player.DefendingPlayer, PlayerDesignation.MONARCH))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "50"
        artist = "Izzy"
        flavorText = "While most in Paliano seek fame through favor, he'll settle for infamy through blood."
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0babeae3-79fe-4d04-b496-e3dc7fa2ad60.jpg?1783937350"
        ruling("2016-08-23", "If the triggered ability that causes the monarch to draw a card goes on the stack, and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
        ruling("2016-08-23", "Being the monarch carries two inherent triggered abilities. \"At the beginning of the monarch's end step, that player draws a card\" and \"Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.\"")
        ruling("2016-08-23", "Abilities that trigger whenever you \"become the monarch\" trigger only if you aren't already the monarch. For example, if you are already the monarch as Custodi Lich enters the battlefield, its last ability won't trigger.")
        ruling("2016-08-23", "Crown-Hunter Hireling can attack only the monarch or a planeswalker controlled by the monarch. This check is done only as attackers are declared. After that point, Crown-Hunter Hireling won't be removed from combat if that player ceases to be the monarch.")
        ruling("2016-08-23", "The game starts with no monarch. Once an effect makes one player the monarch, the game will have exactly one monarch from that point forward.")
    }
}
