package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LavaStorm = card("Lava Storm") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Lava Storm deals 2 damage to each attacking creature or Lava Storm deals 2 damage to each " +
        "blocking creature."

    spell {
        fun burn(creatures: GameObjectFilter) = Effects.ForEachInGroup(
            GroupFilter(creatures), Effects.DealDamage(2, EffectTarget.IterationEntity)
        )
        effect = Effects.ChooseAction(listOf(
            EffectChoice(label = "Deal 2 damage to each attacking creature", effect = burn(GameObjectFilter.Creature.attacking())),
            EffectChoice(label = "Deal 2 damage to each blocking creature", effect = burn(GameObjectFilter.Creature.blocking()))
        ))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "110"
        artist = "Scott Kirschner"
        flavorText = "They say lava conquers all."
        imageUri = "https://cards.scryfall.io/normal/front/6/1/61fcd58e-e5e2-45f4-9edd-300a871ae5f5.jpg?1783946725"
        ruling("2008-04-01", "Lava Storm may be cast at any time, but it will have no effect unless there are attacking or blocking creatures on the battlefield (which exist only during certain steps of the combat phase).")
    }
}
