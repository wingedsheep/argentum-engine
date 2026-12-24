package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AgitatorAnt = card("Agitator Ant") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Insect"
    power = 2
    toughness = 2
    oracleText = "At the beginning of your end step, each player may put two +1/+1 counters on a creature they " +
        "control. Goad each creature that had counters put on it this way. (Until your next turn, those " +
        "creatures attack each combat if able and attack a player other than you if able.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.Pipeline {
            val chosen = collectFrom(Player.ActivePlayerFirst) {
                val creatures = gather(GameObjectFilter.Creature.youControl())
                val picked = chooseUpTo(1, creatures, prompt = "Put two +1/+1 counters on a creature and goad it?")
                // The choosing player puts the counters; the Ant's controller does the goading.
                runCollecting({ record ->
                    Effects.IfYouDo(
                        action = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, picked.asTarget),
                        then = record,
                        successCriterion = SuccessCriterion.CountersAdded,
                    )
                }) { storeEntity(picked.asTarget) }
            }
            run(Effects.ForEachInCollection(chosen, Effects.Goad(EffectTarget.IterationEntity)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "49"
        artist = "Igor Kieryluk"
        imageUri = "https://cards.scryfall.io/normal/front/2/9/29d1122e-ac2d-4d95-829b-7b3b54159a4a.jpg?1783931214"
        ruling("2020-04-17", "If a creature can't have +1/+1 counters put on it, its controller can't choose it just to have it become goaded. If it can have counters put on it but replacement effects cause it not to receive +1/+1 counters, it doesn't become goaded.")
        ruling("2020-04-17", "As Agitator Ant's ability resolves, first you choose which creature you control, if any, to put two +1/+1 counters on, then each other player in turn order does the same, knowing the choices made before them. Then each chosen creature receives its +1/+1 counters and becomes goaded.")
        ruling("2023-06-30", "Attacking with a goaded creature doesn't cause it to stop being goaded. If there is an additional combat phase that turn, or if another player gains control of it before it stops being goaded, it must attack again if able.")
        ruling("2023-06-30", "Being goaded isn't an ability the creature has. Once it's been goaded, it must attack as detailed above even if it loses all abilities.")
        ruling("2023-06-30", "If a creature you control has been goaded by multiple opponents, it must attack one of your opponents that hasn't goaded it, as that fulfills the maximum number of goad requirements. If a creature you control has been goaded by each of your opponents, the creature must attack an opponent (rather than a planeswalker or battle), but you choose which opponent it attacks.")
        ruling("2023-06-30", "If, during a player's declare attackers step, a creature that player controls that's been goaded is tapped, is affected by a spell or ability that says it can't attack, or hasn't been under that player's control continuously since the turn began (and doesn't have haste), then it doesn't attack. If there's a cost associated with having a creature attack a player, its controller isn't forced to pay that cost, so it doesn't have to attack that player.")
        ruling("2023-06-30", "If the creature doesn't meet any of the above exceptions and can attack, it must attack a player other than the controller of the spell or ability that goaded it if able. If the creature can't attack any of those players but could otherwise attack, it must attack a planeswalker an opponent controls, a battle an opponent controls, or a player who goaded it.")
    }
}
