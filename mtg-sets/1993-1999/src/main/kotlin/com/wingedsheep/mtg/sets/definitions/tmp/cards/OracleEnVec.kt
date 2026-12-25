package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OracleEnVec = card("Oracle en-Vec") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "{T}: Target opponent chooses any number of creatures they control. During that player's next " +
        "turn, the chosen creatures attack if able, and other creatures can't attack. At the beginning of " +
        "that turn's end step, destroy each of the chosen creatures that didn't attack this turn. Activate " +
        "only during your turn."

    activatedAbility {
        cost = Costs.Tap
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature, player = t.asPlayer)
            val chosen = chooseAnyNumber(creatures, chooser = Chooser.TargetPlayer)
            run(Effects.ForEachInCollection(chosen, Effects.MarkMustAttackNextTurn(EffectTarget.IterationEntity)))
            run(Effects.CantAttackGroup(
                GroupFilter.AllCreatures,
                duration = Duration.DuringAffectedPlayersNextTurn,
                except = chosen,
                duringTurnOf = t
            ))
            run(Effects.CreateDelayedTrigger(
                step = Step.END,
                timing = DelayedTriggerTiming.NEXT_TURN,
                fireOnPlayer = t,
                expiry = DelayedTriggerExpiry.EndOfPlayersNextTurn(t),
                carry = listOf(chosen),
                effect = Effects.Pipeline {
                    destroy(filter(chosen, GameObjectFilter.Creature.didntAttackThisTurn()))
                }
            ))
        }
        restrictions = listOf(ActivationRestriction.OnlyDuringYourTurn)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Dan Frazier"
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cc538730-c46c-4e5f-bc1f-0efb7765086d.jpg?1783946664"
        ruling("2004-10-04", "The way the card works is that the target player chooses which creatures will attack on their next turn. Creatures which are chosen to attack, but do not attack, are destroyed at the end of that turn. Creatures which are not chosen to be attackers are not affected in any way other than being unable to attack.")
    }
}
