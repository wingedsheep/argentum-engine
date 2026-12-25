package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MaddeningImp = card("Maddening Imp") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Imp"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "{T}: Non-Wall creatures the active player controls attack this turn if able. At the beginning of " +
        "the next end step, destroy each of those creatures that didn't attack this turn. Activate only " +
        "during an opponent's turn and only before combat."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature.notSubtype(Subtype("Wall")).controlledByActivePlayer())
            run(Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Creature.notSubtype(Subtype("Wall")).controlledByActivePlayer()),
                Effects.MarkMustAttackThisTurn(EffectTarget.IterationEntity)
            ))
            run(Effects.CreateDelayedTrigger(
                step = Step.END,
                carry = listOf(creatures),
                effect = Effects.Pipeline {
                    destroy(filter(creatures, GameObjectFilter.Creature.didntAttackThisTurn()))
                }
            ))
        }
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(
            Conditions.All(Conditions.IsOpponentsTurn, Conditions.IsInPhase(Phase.BEGINNING, Phase.PRECOMBAT_MAIN, yoursOnly = false))
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "143"
        artist = "Zina Saunders"
        imageUri = "https://cards.scryfall.io/normal/front/d/d/dda08eb5-c75c-4c21-bfd1-1f04a3575241.jpg?1783946637"
        ruling("2004-10-04", "If a creature can’t attack because of some restriction, or because it is tapped, it is destroyed at the end of the turn.")
    }
}
