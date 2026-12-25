package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OathOfEorl = card("Oath of Eorl") {
    manaCost = "{3}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I — Create two 1/1 white Human Soldier creature tokens.\n" +
        "II — Create two 2/2 red Human Knight creature tokens with trample and haste.\n" +
        "III — Put an indestructible counter on up to one target Human. You become the monarch."

    sagaChapter(1) {
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 2,
            creatureTypes = setOf("Human", "Soldier"),
            colors = setOf(Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/a/6/a6181330-7521-4ec6-be6c-b35487c2d2d4.jpg?1783916047"
        )
    }

    sagaChapter(2) {
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 2,
            creatureTypes = setOf("Human", "Knight"),
            colors = setOf(Color.RED),
            keywords = setOf(Keyword.TRAMPLE, Keyword.HASTE),
            imageUri = "https://cards.scryfall.io/normal/front/4/9/491fc1c3-a46e-4cfd-a749-57f4c96f6aea.jpg?1783916057"
        )
    }

    sagaChapter(3) {
        val t = target(TargetFilter(GameObjectFilter.Creature.withSubtype("Human")), optional = true)
        effect = Effects.AddCounters(CounterType.INDESTRUCTIBLE, 1, t) then Effects.BecomeMonarch()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "64"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1ffc7f95-daed-452e-a114-859b8798055b.jpg?1783916016"
        ruling("2023-06-16", "The game starts with no monarch. Once an effect makes one player the monarch, the game will have exactly one monarch from that point forward. As a player becomes the monarch, the current monarch (if any) ceases being the monarch.")
        ruling("2023-06-16", "If the triggered ability that causes the monarch to draw a card goes on the stack and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
        ruling("2023-06-16", "There are two inherent triggered abilities associated with being the monarch. These triggered abilities have no source and are controlled by the player who was the monarch at the time the abilities triggered. The full texts of these abilities are \"At the beginning of the monarch's end step, that player draws a card\" and \"Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.\"")
        ruling("2023-06-16", "If the monarch leaves the game during another player's turn, that player becomes the monarch. If the monarch leaves the game during their turn, the next player in turn order becomes the monarch.")
        ruling("2023-06-16", "When Oath of Eorl's final chapter ability triggers, you can choose not to target a Human just to become the monarch. However, if you do choose a target, and that target is illegal at the time the ability tries to resolve, the ability won't resolve and none of its effects will happen. You won't become the monarch.")
        ruling("2023-06-16", "If combat damage dealt to the monarch causes that player to lose the game, the triggered ability that causes the controller of the attacking creature to become the monarch doesn't resolve. In most cases, the controller of the attacking creature will still become the monarch as it is likely their turn.")
    }
}
