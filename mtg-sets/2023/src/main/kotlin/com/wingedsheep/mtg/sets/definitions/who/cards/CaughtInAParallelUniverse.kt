package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.references.SeatDirection
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CaughtInAParallelUniverse = card("Caught in a Parallel Universe") {
    colorIdentity = ""
    typeLine = "Phenomenon"
    oracleText = "When you encounter Caught in a Parallel Universe, each player chooses a creature controlled by the player to their left. Each player creates a token that's a copy of the creature they chose, except it has menace. (Then planeswalk away from this phenomenon.)"

    triggeredAbility {
        trigger = VariantTriggers.encounter()
        effect = Effects.Pipeline {
            val chosen = collectFrom(Player.ActivePlayerFirst) {
                val left = EffectTarget.PlayerRef(Player.Neighbor(SeatDirection.LEFT))
                chooseExactly(1, gather(GameObjectFilter.Creature.targetPlayerControls(left)))
            }
            // The chooser sits to the right of the chosen creature's controller.
            run(Effects.ForEachInCollection(
                chosen,
                Effects.CreateTokenCopyOfTarget(
                    EffectTarget.IterationEntity,
                    addedKeywords = setOf(Keyword.MENACE),
                    controller = EffectTarget.PlayerRef(Player.Neighbor(SeatDirection.RIGHT, from = Player.ControllerOfIterationEntity)),
                ),
            ))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "572"
        artist = "Jake Murray"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d8ddc6d0-50cc-4914-a6f2-00fb93d4402a.jpg?1783914484"
    }
}
