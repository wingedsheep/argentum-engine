package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val KiyomaroFirstToStand = card("Kiyomaro, First to Stand") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Spirit"
    oracleText = "Kiyomaro's power and toughness are each equal to the number of cards in your hand.\n" +
        "As long as you have four or more cards in hand, Kiyomaro has vigilance.\n" +
        "Whenever Kiyomaro deals damage, if you have seven or more cards in hand, you gain 7 life."

    dynamicStats(DynamicAmounts.cardsInYourHand())

    staticAbility {
        condition = Conditions.CardsInHandAtLeast(4)
        ability = GrantKeyword(Keyword.VIGILANCE, GroupFilter.source())
    }

    triggeredAbility {
        trigger = Triggers.self.dealsDamage()
        interveningIf = Conditions.CardsInHandAtLeast(7)
        effect = Effects.GainLife(7)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3b3351bb-5c4e-498b-b6c9-94f571baffd5.jpg?1783944169"
        ruling("2005-06-01", "Kiyomaro's power and toughness don't affect whether it has vigilance or the life-gain ability.")
        ruling("2005-06-01", "If you have seven or more cards in hand when Kiyomaro's triggered ability goes on the stack but less than seven when the ability resolves, the ability does nothing.")
        ruling("2005-06-01", "Losing vigilance after attackers are declared doesn't cause Kiyomaro to tap.")
    }
}
