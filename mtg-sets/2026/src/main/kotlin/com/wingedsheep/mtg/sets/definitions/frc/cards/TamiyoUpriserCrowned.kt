package com.wingedsheep.mtg.sets.definitions.frc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient

val TamiyoUpriserCrowned = card("Tamiyo, Upriser Crowned") {
    manaCost = "{4}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Moonfolk Warrior"
    power = 3
    toughness = 5
    oracleText = "Flying, double strike, haste\n" +
        "When Tamiyo enters, you become the monarch.\n" +
        "Whenever one or more creatures deal combat damage to you while you're the monarch, tap those " +
        "creatures and put a stun counter on each of them."

    keywords(Keyword.FLYING, Keyword.DOUBLE_STRIKE, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.BecomeMonarch()
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).dealsCombatDamage(Recipient.You, batch = true)
        triggerRestriction = Conditions.YouAreTheMonarch
        effect = Effects.TapCollection(CollectionSlot.TriggerCaptured) then
            Effects.AddCountersToCollection(CollectionSlot.TriggerCaptured, CounterType.STUN)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Johannes Voss"
        flavorText = "She seized the throne to protect her family first, Kamigawa second."
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d52b0fd-60a4-4e90-bc4a-3200493779d3.jpg?1789644358"
        ruling("2026-08-21", "The game starts with no monarch. Once an effect makes one player the monarch, the game will have exactly one monarch from that point forward. As a player becomes the monarch, the current monarch (if any) ceases being the monarch.")
        ruling("2026-08-21", "If the triggered ability that causes the monarch to draw a card goes on the stack and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
        ruling("2026-08-21", "There are two inherent triggered abilities associated with being the monarch. These triggered abilities have no source and are controlled by the player who was the monarch at the time the abilities triggered. The full texts of these abilities are \"At the beginning of the monarch's end step, that player draws a card\" and \"Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.\"")
        ruling("2026-08-21", "If combat damage dealt to the monarch causes that player to lose the game, the triggered ability that causes the controller of the attacking creature to become the monarch doesn't resolve. In most cases, the controller of the attacking creature will still become the monarch as it is likely their turn.")
        ruling("2026-08-21", "If the monarch leaves the game during another player's turn, that player becomes the monarch. If the monarch leaves the game during their turn, the next player in turn order becomes the monarch.")
    }
}
