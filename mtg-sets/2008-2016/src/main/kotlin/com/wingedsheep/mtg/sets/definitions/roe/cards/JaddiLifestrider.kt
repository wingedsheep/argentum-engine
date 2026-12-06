package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Jaddi Lifestrider
 * {4}{G}
 * Creature — Elemental
 * 2/8
 *
 * When this creature enters, you may tap any number of untapped creatures you control. You gain 2
 * life for each creature tapped this way.
 *
 * Marshaling the Troops' Gather → Choose → Tap pipeline on an ETB trigger: the creatures are chosen
 * as the ability resolves (2010-06-15 ruling), "any number" admits zero (declining the "may"), and
 * Jaddi Lifestrider itself is a legal choice while it is untapped on the battlefield.
 */
val JaddiLifestrider = card("Jaddi Lifestrider") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental"
    oracleText = "When this creature enters, you may tap any number of untapped creatures you control. " +
        "You gain 2 life for each creature tapped this way."
    power = 2
    toughness = 8

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val untapped = gather(
                CardSource.ControlledPermanents(Player.You, GameObjectFilter.Creature.untapped())
            )
            val tapped = chooseAnyNumber(
                from = untapped,
                chooser = Chooser.Controller,
                useTargetingUI = true,
                prompt = "You may tap any number of untapped creatures you control (gain 2 life for each)"
            )
            run(Effects.TapCollection(tapped, tap = true))
            run(Effects.GainLife(tapped.count * 2))
        }
        description = "When this creature enters, you may tap any number of untapped creatures you control. " +
            "You gain 2 life for each creature tapped this way."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "189"
        artist = "Vincent Proce"
        flavorText = "Nature's arms encircle all who are willing to draw close."
        imageUri = "https://cards.scryfall.io/normal/front/2/2/22144b6f-e8a8-4fcb-ac2b-83693481ffba.jpg?1783941965"
        ruling(
            "2010-06-15",
            "You don't choose which creatures to tap until the ability resolves. You may tap Jaddi Lifestrider " +
                "itself this way, assuming it's still on the battlefield untapped by this time."
        )
    }
}
