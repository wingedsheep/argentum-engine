package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.LifeLossFloor
import com.wingedsheep.sdk.scripting.references.Player

val ArchonOfCoronation = card("Archon of Coronation") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Archon"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "When this creature enters, you become the monarch.\n" +
        "As long as you're the monarch, damage doesn't cause you to lose life. (When a creature deals " +
        "combat damage to you, its controller still becomes the monarch.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.BecomeMonarch()
    }

    replacementEffect(
        LifeLossFloor(
            dynamicFloor = DynamicAmounts.lifeTotal(Player.You),
            restrictions = listOf(Conditions.YouAreTheMonarch),
            appliesTo = EventPattern.LifeLossEvent(Player.You),
        )
    )

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "9"
        artist = "Antonio José Manzanedo"
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e367c30-3b77-445e-a1fb-78f6c5971826.jpg?1783928890"
        ruling("2020-11-10", "If the monarch leaves the game during another player's turn, that player becomes the monarch. If the monarch leaves the game during their turn, the next player in turn order becomes the monarch.")
        ruling("2020-11-10", "If combat damage dealt to the monarch causes that player to lose the game, the triggered ability that causes the controller of the attacking creature to become the monarch doesn't resolve. In most cases, the controller of the attacking creature will still become the monarch as it is likely their turn.")
        ruling("2020-11-10", "There are two inherent triggered abilities associated with being the monarch. These triggered abilities have no source and are controlled by the player who was the monarch at the time the abilities triggered. The full texts of these abilities are \"At the beginning of the monarch's end step, that player draws a card\" and \"Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.\"")
        ruling("2020-11-10", "The game starts with no monarch. Once an effect makes one player the monarch, the game will have exactly one monarch from that point forward. As a player becomes the monarch, the current monarch (if any) ceases being the monarch.")
        ruling("2020-11-10", "If the triggered ability that causes the monarch to draw a card goes on the stack and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
        ruling("2020-11-10", "While Archon of Coronation's last ability applies, damage dealt to you still has all effects other than causing you to lose life. For example, abilities that trigger on that damage being dealt still trigger; if the source has lifelink, its controller still gains life; and so on.")
        ruling("2020-11-10", "Combat damage dealt to you by a commander is still tracked, even if it didn't cause you to lose life.")
    }
}
