package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

val PadishahEmperorShaddamIV = card("Padishah Emperor Shaddam IV") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Noble"
    power = 2
    toughness = 4
    oracleText = "When Padishah Emperor Shaddam IV enters, you become the monarch.\n" +
        "Whenever another nontoken creature dies while you're the monarch, you may pay 1 life. If you do, create a Treasure token.\n" +
        "At the beginning of your end step, destroy target creature with the greatest power among creatures your opponents control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.BecomeMonarch()
    }

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.nontoken()).dies()
        // "While" checks the monarch only at the time of death.
        triggerRestriction = Conditions.YouAreTheMonarch
        effect = Effects.MayPay(Effects.PayLife(1), Effects.CreateTreasure())
        description = "Whenever another nontoken creature dies while you're the monarch, you may pay 1 life. If you do, create a Treasure token."
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        val greatest = DynamicAmounts.battlefield(Player.EachOpponent, GameObjectFilter.Creature).maxPower()
        val creature = target(TargetFilter(
            GameObjectFilter.Creature.opponentControls()
                .compareNumericProperty(CardNumericProperty.POWER, ComparisonOperator.EQ, greatest)
        ))
        effect = Effects.Destroy(creature)
        description = "At the beginning of your end step, destroy target creature with the greatest power among creatures your opponents control."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2914"
        artist = "Lixin Yin"
        imageUri = "https://cards.scryfall.io/normal/front/5/2/5254fa46-3984-43ac-902b-e0771b3c6e36.jpg?1796205032"
    }
}
