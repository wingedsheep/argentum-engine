package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LiciaSanguineTribune = card("Licia, Sanguine Tribune") {
    manaCost = "{5}{R}{W}{B}"
    colorIdentity = "WBR"
    typeLine = "Legendary Creature — Vampire Soldier"
    power = 4
    toughness = 4
    oracleText = "This spell costs {1} less to cast for each 1 life you gained this turn.\n" +
        "First strike, lifelink\n" +
        "Pay 5 life: Put three +1/+1 counters on Licia. Activate only during your turn and only once each " +
        "turn."

    keywords(Keyword.FIRST_STRIKE, Keyword.LIFELINK)

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.Dynamic(DynamicAmounts.lifeGainedThisTurn()),
            ),
        )
    }

    activatedAbility {
        cost = Costs.PayLife(5)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 3, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.OnlyDuringYourTurn, ActivationRestriction.OncePerTurn)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "40"
        artist = "Magali Villeneuve"
        flavorText = "\"I give my blood, my life, all I have in exchange for victory.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64eab2ba-ed5e-4757-b42d-c0fc71a96c4c.jpg?1783935937"
        ruling("2017-08-25", "Licia's first ability checks how much life you've gained during the turn, not what your life total is compared to what it was when the turn began. For example, if you start the turn at 30 life, gain 6 life during the turn, then lose 10 life later that turn, Licia still costs {6} less to cast.")
        ruling("2017-08-25", "Licia's first ability reduces only generic mana in its cost. It can't reduce the cost below {R}{W}{B}.")
        ruling("2017-08-25", "If Licia's last ability doesn't resolve once activated, it can't be activated again in the same turn.")
        ruling("2017-08-25", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying, add any cost increases (such as the \"commander tax\"), then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
    }
}
