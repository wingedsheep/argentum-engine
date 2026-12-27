package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.RedirectDamage
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ProtectorOfTheCrown = card("Protector of the Crown") {
    manaCost = "{5}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Giant Soldier"
    power = 2
    toughness = 5
    oracleText = "When this creature enters, you become the monarch.\n" +
        "All damage that would be dealt to you is dealt to this creature instead."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.BecomeMonarch()
    }

    replacementEffect(
        RedirectDamage(
            redirectTo = EffectTarget.Self,
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.You)
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Johannes Voss"
        flavorText = "\"I gladly offer my weapon and my life to the glory of my sovereign.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/4/24447332-4bc5-420d-972c-6d472669cfa3.jpg?1783937364"
        ruling("2016-08-23", "If the triggered ability that causes the monarch to draw a card goes on the stack, and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
        ruling("2016-08-23", "If you control more than one Protector of the Crown, you choose which redirection effect to apply. You can't divide damage dealt by one source. For example, if an attacking creature would deal 6 damage to you and you control two Protectors of the Crown, you may have that damage dealt to either of the Protectors. You can't have 3 damage dealt to each one.")
        ruling("2016-08-23", "The game starts with no monarch. Once an effect makes one player the monarch, the game will have exactly one monarch from that point forward.")
        ruling("2016-08-23", "Being the monarch carries two inherent triggered abilities. \"At the beginning of the monarch's end step, that player draws a card\" and \"Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.\"")
        ruling("2016-08-23", "Applying this redirection effect doesn't change whether the damage is combat damage.")
        ruling("2016-08-23", "Protector of the Crown's last ability doesn't depend on you being the monarch. It will create a redirection effect even if an opponent is the monarch.")
        ruling("2016-08-23", "Abilities that trigger whenever you \"become the monarch\" trigger only if you aren't already the monarch. For example, if you are already the monarch as Custodi Lich enters the battlefield, its last ability won't trigger.")
    }
}
