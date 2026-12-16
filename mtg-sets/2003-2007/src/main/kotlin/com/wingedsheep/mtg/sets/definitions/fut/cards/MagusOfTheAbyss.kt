package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetChooser

/**
 * Magus of the Abyss
 * {3}{B}
 * Creature — Human Wizard
 * 4/3
 *
 * At the beginning of each player's upkeep, destroy target nonartifact creature that player
 * controls of their choice. It can't be regenerated.
 *
 * The Abyss on a body: the ability controller targets, but the upkeep player picks
 * ([TargetChooser.TriggeringPlayer]) from their own nonartifact creatures — so on its
 * controller's upkeep the Magus itself is a legal (and possibly the only) choice.
 */
val MagusOfTheAbyss = card("Magus of the Abyss") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Wizard"
    power = 4
    toughness = 3
    oracleText = "At the beginning of each player's upkeep, destroy target nonartifact creature that " +
        "player controls of their choice. It can't be regenerated."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        val creature = target(
            TargetFilter(GameObjectFilter.Creature.nonartifact().controlledByTriggeringPlayer()),
            chooser = TargetChooser.TriggeringPlayer,
        )
        effect = Effects.Destroy(creature, noRegenerate = true)
        description = "At the beginning of each player's upkeep, destroy target nonartifact creature " +
            "that player controls of their choice. It can't be regenerated."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "70"
        artist = "Kev Walker"
        flavorText = "He climbs a staircase of falling souls, fighting the continuous pull of the void."
        imageUri = "https://cards.scryfall.io/normal/front/1/0/1005a22c-491b-4969-befb-406c42fcec68.jpg?1783943114"
        ruling(
            "2020-08-07",
            "Even though the player whose upkeep it is chooses the target creature, you control the " +
                "ability. An opponent can't target a creature with hexproof they control.",
        )
    }
}
