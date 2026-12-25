package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.references.Player

val ChaosDefiler = card("Chaos Defiler") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Artifact Creature — Demon Construct"
    power = 5
    toughness = 4
    oracleText = "Trample\n" +
        "Battle Cannon — When this creature enters or dies, for each opponent, choose a nonland permanent " +
        "that player controls. Destroy one of them chosen at random."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.dies())
        effect = Effects.Pipeline {
            val chosen = collectFrom(Player.EachOpponent) {
                val candidates = gather(GameObjectFilter.NonlandPermanent.youControl())
                chooseExactly(
                    1, candidates, chooser = Chooser.SourceController,
                    prompt = "Choose a nonland permanent this opponent controls", useTargetingUI = true
                )
            }
            destroy(chooseRandom(1, filter(chosen, GameObjectFilter.Permanent.withoutKeyword(Keyword.INDESTRUCTIBLE))))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "110"
        artist = "Games Workshop"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c0f2873-5849-4cab-855a-2fbbc41dbb6c.jpg?1783920860"
        ruling("2022-10-07", "If you choose one or more permanents with indestructible, and there are any permanents chosen which do not have indestructible, one of the permanents without indestructible will be randomly chosen and destroyed.")
    }
}
