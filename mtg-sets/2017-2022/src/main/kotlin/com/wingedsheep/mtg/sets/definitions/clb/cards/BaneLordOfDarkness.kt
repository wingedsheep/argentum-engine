package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.CardNumericProperty
import com.wingedsheep.sdk.scripting.values.DynamicAmount

val BaneLordOfDarkness = card("Bane, Lord of Darkness") {
    manaCost = "{1}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — God"
    power = 5
    toughness = 2
    oracleText = "As long as your life total is less than or equal to half your starting life total, Bane has " +
        "indestructible.\n" +
        "Whenever another nontoken creature you control dies, target opponent may have you draw a card. If " +
        "they don't, you may put a creature card with equal or lesser toughness from your hand onto the " +
        "battlefield."

    staticAbility {
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE, GroupFilter.source())
        condition = Conditions.CompareAmounts(DynamicAmount.Add(DynamicAmounts.lifeTotal(Player.You), DynamicAmounts.lifeTotal(Player.You)), ComparisonOperator.LTE, DynamicAmounts.startingLifeTotal())
    }

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl().nontoken()).dies()
        val t = target(Targets.Opponent)
        effect = Effects.May(
            Effects.DrawCards(1), decisionMaker = t,
            otherwise = Effects.Pipeline {
            val hand = gather(Zone.HAND, filter = GameObjectFilter.Creature.compareNumericProperty(
                CardNumericProperty.TOUGHNESS, ComparisonOperator.LTE, DynamicAmounts.triggeringToughness()
            ))
            move(chooseUpTo(1, hand), CardDestination.ToZone(Zone.BATTLEFIELD))
        }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "267"
        artist = "Billy Christian"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1a576d17-693d-4cc1-bb5b-bf81c74de03b.jpg?1783922697"
        ruling("2022-06-10", "Bane's last ability looks at the toughness of the creature that died, not Bane's toughness.")
        ruling("2022-06-10", "If Bane, Lord of Darkness is dealt lethal damage at the same time that its controller's life total is reduced to less than or equal to half their starting life total, Bane will have indestructible at the time state-based actions are performed and survive.")
    }
}
