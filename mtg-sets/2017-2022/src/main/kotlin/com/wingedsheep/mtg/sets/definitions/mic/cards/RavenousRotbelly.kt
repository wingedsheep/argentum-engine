package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val RavenousRotbelly = card("Ravenous Rotbelly") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Horror"
    power = 4
    toughness = 5
    oracleText = "When this creature enters, you may sacrifice up to three Zombies. When you sacrifice one or more " +
        "Zombies this way, each opponent sacrifices that many creatures of their choice."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val zombies = gather(CardSource.ControlledPermanents(
                filter = GameObjectFilter.Permanent.withSubtype("Zombie"),
                forSacrifice = true
            ))
            val chosen = chooseUpTo(3, zombies, prompt = "Choose up to three Zombies to sacrifice")
            ifNotEmpty(chosen) {
                run(Effects.ReflexiveTrigger(
                    action = Effects.Pipeline { sacrifice(chosen) },
                    optional = false,
                    reflexiveEffect = Effects.Pipeline {
                        val victims = collectFrom(Player.EachOpponent) {
                            val creatures = gather(CardSource.ControlledPermanents(
                                filter = GameObjectFilter.Creature, forSacrifice = true
                            ))
                            chooseExactly(DynamicAmounts.permanentsSacrificedThisWay(), creatures, prompt = "Choose creatures to sacrifice")
                        }
                        sacrifice(victims)
                    },
                    descriptionOverride = "Each opponent sacrifices that many creatures of their choice."
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Nils Hamm"
        flavorText = "The patrol found the graf empty save for a few well-chewed bones."
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d58d8968-825b-453d-b109-8f975cd99322.jpg?1783925376"
        ruling("2021-09-24", "After you sacrifice one or more Zombies, a second ability triggers. Players may respond to it before they have to sacrifice creatures.")
        ruling("2021-09-24", "As the reflexive triggered ability resolves, first the next opponent in turn order (or, if it's an opponent's turn, the opponent whose turn it is) chooses the creatures they plan to sacrifice. Then each other opponent in turn order does the same. Finally all chosen creatures are sacrificed at the same time.")
    }
}
