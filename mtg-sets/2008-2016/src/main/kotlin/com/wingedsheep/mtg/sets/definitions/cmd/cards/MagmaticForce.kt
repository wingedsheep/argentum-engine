package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MagmaticForce = card("Magmatic Force") {
    manaCost = "{5}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 7
    toughness = 7
    oracleText = "At the beginning of each upkeep, this creature deals 3 damage to any target."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        val victim = target(Targets.Any)
        effect = Effects.DealDamage(3, victim)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "128"
        artist = "Jung Park"
        flavorText = "\"Granted, it's the pinnacle of utter destructiveness. So what would you call *two* of them?\"\n—Riku of Two Reflections"
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5d2a73cf-8172-46ad-af6d-ae9cad33b225.jpg?1783941206"
        ruling("2011-09-22", "In a Two-Headed Giant game, this ability triggers once at the beginning of each team’s upkeep.")
        ruling("2011-09-22", "The controller of Magmatic Force when its ability triggers always chooses the target, even when the ability triggers during another player’s upkeep.")
    }
}
