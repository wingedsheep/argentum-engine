package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MyWillIsIrresistible = card("My Will Is Irresistible") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, choose up to three nonland permanents you don't control. Target opponent chooses one of those permanents. You gain control of the rest."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        target(Targets.Opponent)
        effect = Effects.Pipeline {
            val notYours = GameObjectFilter.NonlandPermanent.withControllerPredicate(
                ControllerPredicate.Not(ControllerPredicate.ControlledByYou)
            )
            val selected = chooseUpTo(3, gather(notYours), prompt = "Choose up to three nonland permanents you don't control")
            val kept = chooseExactly(
                1, selected,
                chooser = Chooser.TargetPlayer,
                prompt = "Choose which permanent keeps its controller"
            )
            val stolen = exclude(selected, kept)
            run(Effects.ForEachInCollection(stolen, Effects.GainControl(EffectTarget.IterationEntity)))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "347"
        artist = "Samuel Araya"
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee4f0194-3ad0-49ab-8114-61961f4dd0e2.jpg?1783909548"
        ruling("2024-09-20", "If the target opponent is an illegal target as the triggered ability tries to resolve, it won't resolve and none of its effects will happen.")
    }
}
