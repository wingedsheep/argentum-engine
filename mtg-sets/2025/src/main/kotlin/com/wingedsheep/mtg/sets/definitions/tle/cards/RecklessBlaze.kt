package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RecklessBlaze = card("Reckless Blaze") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery — Lesson"
    oracleText = "Reckless Blaze deals 5 damage to each creature. Whenever a creature you control dealt damage this " +
        "way dies this turn, add {R}."

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature),
            Effects.DealDamage(5, EffectTarget.IterationEntity)
        ) then Effects.ForEachInGroup(
            // Every damaged creature, whoever controls it now: "you control" is read as it dies.
            GroupFilter(GameObjectFilter.Creature.wasDealtDamageBySourceThisTurn()),
            Effects.CreateDelayedTrigger(
                trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dies(),
                watchedTarget = EffectTarget.IterationEntity,
                effect = Effects.AddMana(Color.RED)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "124"
        artist = "NIJIMAARC"
        flavorText = "Aang learned the hard way not to play with fire."
        imageUri = "https://cards.scryfall.io/normal/front/8/2/82c686f9-b403-4ab2-af5d-cf586e18ecf5.jpg?1783904817"
    }
}
