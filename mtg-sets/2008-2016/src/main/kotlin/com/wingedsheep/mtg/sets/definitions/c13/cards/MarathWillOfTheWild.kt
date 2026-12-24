package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MarathWillOfTheWild = card("Marath, Will of the Wild") {
    manaCost = "{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Legendary Creature — Elemental Beast"
    power = 0
    toughness = 0
    oracleText = "Marath enters with a number of +1/+1 counters on it equal to the amount of mana spent to cast it.\n" +
        "{X}, Remove X +1/+1 counters from Marath: Choose one —\n" +
        "• Put X +1/+1 counters on target creature. X can't be 0.\n" +
        "• Marath deals X damage to any target. X can't be 0.\n" +
        "• Create an X/X green Elemental creature token. X can't be 0."

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.totalManaSpent()))

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{X}"),
            Costs.RemoveXCounters(counterType = CounterType.PLUS_ONE_PLUS_ONE, self = true),
        )
        minimumXValue = 1
        val x = DynamicAmounts.xValue()
        effect = Effects.Modal(
            listOf(
                mode("Put X +1/+1 counters on target creature") {
                    val creature = target(TargetFilter.Creature)
                    effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, x, creature)
                },
                mode("Deal X damage to any target") {
                    val recipient = target(Targets.Any)
                    effect = Effects.DealDamage(x, recipient)
                },
                mode("Create an X/X green Elemental creature token") {
                    effect = Effects.CreateDynamicToken(
                        dynamicPower = x,
                        dynamicToughness = x,
                        colors = setOf(Color.GREEN),
                        creatureTypes = setOf("Elemental"),
                        imageUri = "https://cards.scryfall.io/normal/front/0/0/008695e6-6d6f-4c16-bf05-377e8cc5f5ff.jpg?1783911524",
                    )
                },
            )
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "198"
        artist = "Tyler Jacobson"
        imageUri = "https://cards.scryfall.io/normal/front/5/7/57afa796-db46-45ff-91bd-f02922e5f33d.jpg?1783939649"
        ruling("2014-02-01", "The amount of mana you spent to cast this creature is usually equal to its mana value. However, you also include any additional costs you pay, including the cost imposed for casting your commander from the command zone.")
        ruling("2014-02-01", "If Marath enters the battlefield without being cast, then no mana was spent to cast it. It will therefore enter the battlefield without any +1/+1 counters. If no other effects are increasing its toughness at that time, it will subsequently be put into its owner's graveyard as a state-based action.")
        ruling("2014-02-01", "You can't choose to pay extra mana to cast a creature spell unless something instructs you to.")
        ruling("2020-11-10", "You can't choose to pay extra mana to cast a creature spell unless something instructs you to.")
        ruling("2020-11-10", "You announce the value of X as you activate the ability, and all instances of X in the activation cost are equal to the announced value. For example, if you choose 2 as the value of X, then you pay 2 and remove two +1/+1 counters to pay the cost.")
        ruling("2020-11-10", "If Marath enters the battlefield without being cast, then no mana was spent to cast it. It will therefore enter the battlefield without any +1/+1 counters. If no other effects are increasing its toughness at that time, it will subsequently be put into its owner's graveyard as a state-based action.")
        ruling("2020-11-10", "The amount of mana you spent to cast this creature is usually equal to its mana value. However, you also include any additional costs you pay, including the cost imposed for casting your commander from the command zone.")
    }
}
