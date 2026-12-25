package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.core.CounterType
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

val LeinoreAutumnSovereign = card("Leinore, Autumn Sovereign") {
    manaCost = "{2}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Human Noble"
    power = 0
    toughness = 4
    oracleText = "Coven — At the beginning of combat on your turn, put a +1/+1 counter on up to one target creature " +
        "you control. Then if you control three or more creatures with different powers, draw a card."

    val coven = Conditions.CompareAmounts(
        DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).distinctValues(CardNumericProperty.POWER),
        ComparisonOperator.GTE,
        3
    )

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val creature = target(TargetFilter.CreatureYouControl, optional = true)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature) then
            Effects.If(coven, Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Fariba Khamseh"
        flavorText = "She keeps the festival's revels from faltering, infusing the witches' rituals with hope."
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd7e1645-ea8f-41c4-b3ee-58f44fc5c574.jpg?1783925384"
        ruling("2021-09-24", "A creature has different power from another if their powers are different numbers. For example, a 1/1 creature and a 2/1 creature have different powers.")
        ruling("2021-09-24", "For three creatures to have different powers from one another, each of their powers needs to be different. A 1/1 creature, a 2/1 creature, and another 2/1 creature aren't three creatures with different powers, even though both 2/1 creatures have different power than the 1/1 creature.")
        ruling("2021-09-24", "Many coven abilities, such as that of Dawnhart Wardens above, are triggered abilities with intervening if clauses. You must control three or more creatures with different powers at the time the ability triggers and at the time the ability tries to resolve. They do not, however, need to be the same set of creatures in both cases.")
    }
}
