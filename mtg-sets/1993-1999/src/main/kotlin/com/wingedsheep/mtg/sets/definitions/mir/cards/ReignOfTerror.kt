package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ReignOfTerror = card("Reign of Terror") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy all green creatures or all white creatures. They can't be regenerated. You lose 2 life " +
        "for each creature that died this way."

    spell {
        fun destroyColor(color: Color) = Effects.Pipeline {
            val victims = gather(GameObjectFilter.Creature.withColor(color))
            val destroyed = moveTracked(
                victims, CardDestination.ToZone(Zone.GRAVEYARD),
                moveType = MoveType.Destroy, noRegenerate = true
            )
            val died = filter(destroyed, GameObjectFilter.Any.currentlyIn(Zone.GRAVEYARD))
            run(Effects.LoseLife(died.count * 2, EffectTarget.Controller))
        }

        effect = Effects.ChooseAction(
            listOf(
                EffectChoice("Destroy all green creatures", destroyColor(Color.GREEN)),
                EffectChoice("Destroy all white creatures", destroyColor(Color.WHITE))
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "137"
        artist = "Gary Leach"
        flavorText = "\"I don't know what takes them; they die around me without time to scream.\"\n—Scout Ekemet, final journal"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7bd83049-aec1-4911-bc70-39adba04b174.jpg?1783947090"
    }
}
