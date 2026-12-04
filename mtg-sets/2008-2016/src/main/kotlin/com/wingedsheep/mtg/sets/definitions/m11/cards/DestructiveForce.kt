package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Destructive Force
 * {5}{R}{R}
 * Sorcery
 * Each player sacrifices five lands of their choice. Destructive Force deals 5 damage to each creature.
 *
 * Wildfire's shape at five: [Effects.Sacrifice] naming [Player.Each] (each player picks their own
 * lands), then [Effects.ForEachInGroup] dealing 5 to every creature.
 */
val DestructiveForce = card("Destructive Force") {
    manaCost = "{5}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Each player sacrifices five lands of their choice. Destructive Force deals 5 damage to each creature."

    spell {
        effect = Effects.Sacrifice(
            GameObjectFilter.Land,
            5,
            EffectTarget.PlayerRef(Player.Each)
        ) then
            Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Creature),
                Effects.DealDamage(5, EffectTarget.IterationEntity)
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "133"
        artist = "Jung Park"
        flavorText = "The end of the world rarely comes quietly."
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1abde258-08e0-4762-8142-38e08a960f9d.jpg"
    }
}
