package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ThornOfTheBlackRose = card("Thorn of the Black Rose") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Assassin"
    power = 1
    toughness = 3
    oracleText = "Deathtouch\n" +
        "When this creature enters, you become the monarch."

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.BecomeMonarch()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "48"
        artist = "David Gaillet"
        flavorText = "If bribery and intimidation fail, Marchesa turns to her favorite form of bureaucracy."
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e4829c6-50d4-4602-af78-59249486a97c.jpg?1783937352"
        ruling("2016-08-23", "Abilities that trigger whenever you \"become the monarch\" trigger only if you aren't already the monarch. For example, if you are already the monarch as Custodi Lich enters the battlefield, its last ability won't trigger.")
        ruling("2016-08-23", "The game starts with no monarch. Once an effect makes one player the monarch, the game will have exactly one monarch from that point forward.")
        ruling("2016-08-23", "If the triggered ability that causes the monarch to draw a card goes on the stack, and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
        ruling("2016-08-23", "Being the monarch carries two inherent triggered abilities. \"At the beginning of the monarch's end step, that player draws a card\" and \"Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.\"")
        ruling("2020-11-10", "There are two inherent triggered abilities associated with being the monarch. These triggered abilities have no source and are controlled by the player who was the monarch at the time the abilities triggered. The full texts of these abilities are \"At the beginning of the monarch's end step, that player draws a card\" and \"Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.\"")
        ruling("2020-11-10", "If the triggered ability that causes the monarch to draw a card goes on the stack and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
        ruling("2020-11-10", "If the monarch leaves the game during another player's turn, that player becomes the monarch. If the monarch leaves the game during their turn, the next player in turn order becomes the monarch.")
        ruling("2020-11-10", "The game starts with no monarch. Once an effect makes one player the monarch, the game will have exactly one monarch from that point forward. As a player becomes the monarch, the current monarch (if any) ceases being the monarch.")
        ruling("2020-11-10", "If combat damage dealt to the monarch causes that player to lose the game, the triggered ability that causes the controller of the attacking creature to become the monarch doesn't resolve. In most cases, the controller of the attacking creature will still become the monarch as it is likely their turn.")
    }
}
