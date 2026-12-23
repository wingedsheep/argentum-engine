package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SeedsOfInnocence = card("Seeds of Innocence") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Destroy all artifacts. They can't be regenerated. The controller of each of those artifacts gains " +
        "life equal to its mana value."

    spell {
        effect = Effects.Pipeline {
            // Each affected artifact counts, even one that survives destruction.
            val artifacts = gather(GameObjectFilter.Artifact)
            destroy(artifacts, noRegenerate = true)
            run(Effects.ForEachInCollection(
                artifacts,
                Effects.GainLife(
                    DynamicAmounts.manaValueOf(EffectTarget.IterationEntity),
                    EffectTarget.PlayerRef(Player.ControllerOfIterationEntity)
                )
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "241"
        artist = "Junior Tomlin"
        flavorText = "\"I have hidden from the machinations of Zhalfir for centuries. Why should I join *your* campaign?\"\n—Jolrael"
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f9c868f5-0f90-4f7e-bafb-c45d2372fe06.jpg?1783947059"
    }
}
