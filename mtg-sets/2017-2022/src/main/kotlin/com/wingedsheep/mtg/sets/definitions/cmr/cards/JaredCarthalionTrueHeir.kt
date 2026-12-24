package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JaredCarthalionTrueHeir = card("Jared Carthalion, True Heir") {
    manaCost = "{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Legendary Creature — Human Warrior"
    power = 3
    toughness = 3
    oracleText = "When Jared Carthalion enters, target opponent becomes the monarch. You can't become the monarch " +
        "this turn.\n" +
        "If damage would be dealt to Jared Carthalion while you're the monarch, prevent that damage and " +
        "put that many +1/+1 counters on it."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.Opponent)
        effect = Effects.BecomeMonarch(t, barredUntilEndOfTurn = EffectTarget.Controller)
    }

    replacementEffect(
        PreventDamage(
            restrictions = listOf(Conditions.YouAreTheMonarch),
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.Self),
            onPrevented = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.preventedDamage(), EffectTarget.Self),
        ),
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "281"
        artist = "Lius Lasahido"
        flavorText = "\"I'm here for what's mine.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/1/81bd293b-07b9-4d7c-826a-948d5b01ab5e.jpg?1783928772"
        ruling("2020-11-10", "If the first ability resolves but the target opponent can't become the monarch (perhaps because they also had a Jared Carthalion enter the battlefield earlier in the turn), the current monarch stays the monarch, even if that player is you.")
        ruling("2020-11-10", "The game starts with no monarch. Once an effect makes one player the monarch, the game will have exactly one monarch from that point forward. As a player becomes the monarch, the current monarch (if any) ceases being the monarch.")
        ruling("2020-11-10", "If the triggered ability that causes the monarch to draw a card goes on the stack and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
        ruling("2020-11-10", "If combat damage dealt to the monarch causes that player to lose the game, the triggered ability that causes the controller of the attacking creature to become the monarch doesn't resolve. In most cases, the controller of the attacking creature will still become the monarch as it is likely their turn.")
        ruling("2020-11-10", "There are two inherent triggered abilities associated with being the monarch. These triggered abilities have no source and are controlled by the player who was the monarch at the time the abilities triggered. The full texts of these abilities are \"At the beginning of the monarch's end step, that player draws a card\" and \"Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.\"")
        ruling("2020-11-10", "If damage that can't be prevented is dealt to Jared Carthalion while you're the monarch, the damage is dealt and you'll simultaneously put that many +1/+1 counters on it, all before the game checks for lethal damage.")
        ruling("2020-11-10", "If the monarch leaves the game during another player's turn, that player becomes the monarch. If the monarch leaves the game during their turn, the next player in turn order becomes the monarch.")
        ruling("2020-11-10", "If you're the monarch and damage would be dealt to Jared Carthalion at the same time combat damage is dealt to you, Jared Carthalion's last ability will prevent damage and put counters on it before the triggered ability that makes another player the monarch resolves.")
    }
}
