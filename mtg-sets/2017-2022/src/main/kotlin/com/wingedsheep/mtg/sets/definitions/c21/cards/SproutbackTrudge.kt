package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SproutbackTrudge = card("Sproutback Trudge") {
    manaCost = "{7}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Fungus Beast"
    power = 9
    toughness = 7
    oracleText = "This spell costs {X} less to cast, where X is the amount of life you gained this turn.\n" +
        "Trample\n" +
        "At the beginning of your end step, if you gained life this turn, you may cast this creature from " +
        "your graveyard."

    keywords(Keyword.TRAMPLE)

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.Dynamic(DynamicAmounts.lifeGainedThisTurn()),
            ),
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        triggerZone = Zone.GRAVEYARD
        interveningIf = Conditions.YouGainedLifeThisTurn
        effect = Effects.Pipeline {
            val card = gather(CardSource.Entity(EffectTarget.Self))
            ifNotEmpty(card, GameObjectFilter.Any.currentlyIn(Zone.GRAVEYARD)) {
                run(Effects.May(Effects.CastFromCollection(card), prompt = "Cast Sproutback Trudge from your graveyard?"))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "68"
        artist = "Filip Burburan"
        imageUri = "https://cards.scryfall.io/normal/front/d/b/dbf26e54-bdfe-4da8-acbb-4f1a98faba49.jpg?1783927585"
        ruling("2021-04-16", "You still need to pay the cost to cast Sproutback Trudge from your graveyard.")
        ruling("2021-04-16", "Sproutback Trudge’s ability counts the total amount of life gained without considering any life you lost during that turn. For example, if you lost 3 life and gained 4 life earlier in the turn, Sproutback Trudge will cost {3}{G}{G}.")
        ruling("2021-04-16", "The cost reduction can reduce only generic mana in a spell’s total cost. It can’t reduce the cost to cast Sproutback Trudge beyond {G}{G}.")
        ruling("2021-04-16", "You need to gain life before the end step begins for the last ability to trigger.")
        ruling("2021-04-16", "To determine the total cost of a spell, start with the mana cost or alternative cost you’re paying, add any cost increases, then apply any cost reductions (such as that of Sproutback Trudge’s first ability). Sproutback Trudge’s mana value is always 9, no matter what the total cost to cast the spell was.")
    }
}
