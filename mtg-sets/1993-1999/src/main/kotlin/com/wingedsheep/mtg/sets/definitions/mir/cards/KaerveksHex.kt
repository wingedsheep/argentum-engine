package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KaerveksHex = card("Kaervek's Hex") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Kaervek's Hex deals 1 damage to each nonblack creature and an additional 1 damage to each green " +
        "creature."

    spell {
        // A green nonblack creature takes a single 2-damage hit. Black-green creatures take 1.
        val nonblack = GameObjectFilter.Creature.notColor(Color.BLACK)
        val green = GameObjectFilter.Creature.withColor(Color.GREEN)
        effect = Effects.ForEachInGroup(
            GroupFilter(nonblack or green),
            Effects.If(
                Conditions.TargetMatchesFilter(nonblack.withColor(Color.GREEN), EffectTarget.IterationEntity),
                Effects.DealDamage(2, EffectTarget.IterationEntity),
                Effects.DealDamage(1, EffectTarget.IterationEntity)
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "130"
        artist = "Ian Miller"
        flavorText = "\"If the curse does not strike you dead, question your soul.\"\n—Kaervek"
        imageUri = "https://cards.scryfall.io/normal/front/0/9/097910fb-7c48-4535-8ffc-b521d08294b0.jpg?1783947090"
        ruling("2013-04-15", "If a creature is both black and green, Kaervek’s Hex will deal 1 damage to that creature.")
    }
}
