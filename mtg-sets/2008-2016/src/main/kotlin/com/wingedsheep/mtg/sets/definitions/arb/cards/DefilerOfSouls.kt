package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Defiler of Souls
 * {3}{B}{B}{R}
 * Creature — Demon
 * 5/5
 * Flying
 * At the beginning of each player's upkeep, that player sacrifices a monocolored creature of their choice.
 */
val DefilerOfSouls = card("Defiler of Souls") {
    manaCost = "{3}{B}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Demon"
    power = 5
    toughness = 5
    oracleText = "Flying\nAt the beginning of each player's upkeep, that player sacrifices a monocolored creature of their choice."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.Sacrifice(
            GameObjectFilter.Creature.monocolored(),
            1,
            EffectTarget.PlayerRef(Player.TriggeringPlayer)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "37"
        artist = "Paul Bonner"
        flavorText = "\"Stray not into sin, lest you face the doorman of an insatiable tomb.\"\n—Prayer of Asha"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16e8b418-04af-4b99-b8fd-deb1fe21a61c.jpg?1783942435"
    }
}
