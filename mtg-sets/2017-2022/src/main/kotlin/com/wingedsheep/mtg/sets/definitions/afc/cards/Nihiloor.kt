package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Nihiloor = card("Nihiloor") {
    manaCost = "{2}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Horror"
    power = 3
    toughness = 5
    oracleText = "When Nihiloor enters, for each opponent, tap up to one untapped creature you control. When you " +
        "do, gain control of target creature that player controls with power less than or equal to the " +
        "tapped creature's power for as long as you control Nihiloor.\n" +
        "Whenever you attack with a creature an opponent owns, you gain 2 life and that player loses 2 life."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val available = gather(GameObjectFilter.Creature.youControl().untapped())
            val (creatures, opponents) = chooseOnePerPlayer(
                Player.EachOpponent, available, "Choose a creature to tap for this opponent"
            )
            run(Effects.TapCollection(creatures))
            forEachPair(creatures, opponents, Effects.ReflexiveTrigger(action = Effects.Nothing, optional = false) {
                val creature = target(TargetFilter.Creature.controlledByTriggeringPlayer().powerAtMostEntity(EffectTarget.TriggeringEntity))
                effect = Effects.GainControl(creature, Duration.WhileYouControlSource("Nihiloor"))
            })
        }
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withControllerPredicate(ControllerPredicate.And(
            listOf(ControllerPredicate.ControlledByYou, ControllerPredicate.OwnedByOpponent)
        ))).attacks()
        effect = Effects.GainLife(2) then
            Effects.LoseLife(2, EffectTarget.PlayerRef(Player.OwnerOfTriggeringEntity))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "53"
        artist = "Chris Rallis"
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a652ac92-4e61-45ec-866e-baafefd355e5.jpg?1783926238"
        ruling("2021-07-23", "As Nihiloor's first triggered ability resolves, you choose up to one creature for each opponent, and tap them all at the same time. Then, a separate triggered ability is put on the stack for each creature you tapped this way. Those abilities are placed on the stack in the order you choose. If tapping those creature caused any other abilities you control to trigger, those are also placed on the stack at this time.")
        ruling("2021-07-23", "Both the tapped creature's power and the target creature's power are checked both as you put the ability on the stack and as the ability resolves in order to make sure the target is legal.")
        ruling("2021-07-23", "If the tapped creature is no longer on the battlefield as the trigger resolves, use its last existence on the battlefield to determine whether the target is still legal as the ability resolves.")
        ruling("2021-07-23", "If Nihiloor leaves the battlefield before its enters-the-battlefield ability resolves or before its reflexive triggered abilities resolve, then you won't gain control of any creatures.")
        ruling("2021-07-23", "If a creature you tapped for Nihiloor's ability is somehow no longer tapped as the reflexive triggered ability resolves, that ability will still resolve and you will still gain control of the target as long as it has less power than the creature you tapped.")
    }
}
