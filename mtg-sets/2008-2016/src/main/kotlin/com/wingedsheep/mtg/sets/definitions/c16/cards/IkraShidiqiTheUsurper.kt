package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.events.Recipient

val IkraShidiqiTheUsurper = card("Ikra Shidiqi, the Usurper") {
    manaCost = "{3}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Snake Wizard"
    power = 3
    toughness = 7
    oracleText = "Menace\n" +
        "Whenever a creature you control deals combat damage to a player, you gain life equal to that " +
        "creature's toughness.\n" +
        "Partner (You can have two commanders if both have partner.)"

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.GainLife(DynamicAmounts.triggeringToughness())
    }

    keywordAbility(KeywordAbility.partner())

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "32"
        artist = "Josu Hernaiz"
        flavorText = "\"Now the scaled ones rule Tarkir.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/6/460165df-32db-4773-805e-edd6f18af5d6.jpg?1783937085"
        ruling("2020-11-10", "You can choose two commanders with partner that are the same color or colors. In Commander Draft, you can even choose two of the same commander with partner if you drafted them. If you do this, make sure you keep the number of times you've cast each from the command zone clear for \"commander tax\" purposes.")
        ruling("2020-11-10", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2020-11-10", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2020-11-10", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Falthis and Kediss are your commanders, your deck may contain cards with black and/or red in their color identity, but not cards with green, white, or blue.")
        ruling("2020-11-10", "The amount of life you gain is determined as Ikra Shidiqi's triggered ability resolves. If that creature is no longer on the battlefield, use its toughness as it last existed on the battlefield to determine how much life to gain.")
        ruling("2020-11-10", "To have two commanders, both must have the partner ability as the game begins. Losing the ability during the game doesn't cause either to cease to be your commander.")
        ruling("2020-11-10", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2020-11-10", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from any one of them, not from both of them combined.")
    }
}
