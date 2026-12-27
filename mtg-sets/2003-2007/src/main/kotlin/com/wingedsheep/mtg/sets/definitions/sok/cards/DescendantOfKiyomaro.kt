package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val DescendantOfKiyomaro = card("Descendant of Kiyomaro") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 3
    oracleText = "As long as you have more cards in hand than each opponent, this creature gets +1/+2 and has \"Whenever this creature deals combat damage, you gain 3 life.\""

    val active = Conditions.CompareAmounts(
        DynamicAmounts.cardsInYourHand(), ComparisonOperator.GT,
        DynamicAmounts.greatestAmongPlayers(DynamicAmounts.cardsInYourHand(), Player.EachOpponent)
    )

    staticAbility {
        condition = active
        ability = ModifyStats(1, 2, GroupFilter.source())
    }

    staticAbility {
        condition = active
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.dealsCombatDamage()
                effect = Effects.GainLife(3)
            },
            filter = GroupFilter.source()
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "7"
        artist = "Christopher Rush"
        flavorText = "\"The blood of Kiyomaro flows in my veins. He did not let Eiganjo fall and neither shall I.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/5/354af7fc-fd15-4209-b3e8-8729a401b6a6.jpg?1783944173"
        ruling("2005-06-01", "Changing the number of cards in any player’s hand can cause Descendant of Kiyomaro to lose the life-gain triggered ability. Once an ability triggers, however, it exists independently of its source.")
        ruling("2005-06-01", "If any opponent has more cards or as many cards in hand as Descendant of Kiyomaro’s controller, Descendant of Kiyomaro doesn’t get any bonus.")
    }
}
