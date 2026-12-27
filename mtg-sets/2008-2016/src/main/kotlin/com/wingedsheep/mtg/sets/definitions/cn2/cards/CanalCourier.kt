package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CanalCourier = card("Canal Courier") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Rogue"
    power = 3
    toughness = 5
    oracleText = "When this creature enters, you become the monarch.\n" +
        "Whenever this creature and another creature attack different players, this creature can't be blocked this combat."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.BecomeMonarch()
    }

    triggeredAbility {
        trigger = Triggers.self.attacks(setOf(AttackPredicate.DefenderIsPlayer))
        triggerRestriction = Conditions.CompareAmounts(DynamicAmounts.opponentsAttackedThisCombat(), ComparisonOperator.GTE, 2)
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.Self, Duration.EndOfCombat)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "28"
        artist = "Raymond Swanland"
        flavorText = "The most effective roadways in Paliano aren't roads at all."
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a3af3351-9457-443c-b31f-a57a2fc9be46.jpg?1783937359"
        ruling("2016-08-23", "Abilities that trigger whenever you “become the monarch” trigger only if you aren’t already the monarch. For example, if you are already the monarch as Custodi Lich enters the battlefield, its last ability won’t trigger.")
        ruling("2016-08-23", "Being the monarch carries two inherent triggered abilities. “At the beginning of the monarch’s end step, that player draws a card” and “Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.”")
        ruling("2016-08-23", "If the triggered ability that causes the monarch to draw a card goes on the stack, and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
        ruling("2016-08-23", "The game starts with no monarch. Once an effect makes one player the monarch, the game will have exactly one monarch from that point forward.")
        ruling("2016-08-23", "Attacking a planeswalker isn’t the same thing as attacking a player. Both Canal Courier and the other creature must attack different players for the last ability to trigger.")
    }
}
