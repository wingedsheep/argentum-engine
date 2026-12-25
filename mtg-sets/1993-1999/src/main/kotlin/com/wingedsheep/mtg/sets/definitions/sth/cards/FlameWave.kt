package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FlameWave = card("Flame Wave") {
    manaCost = "{3}{R}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Flame Wave deals 4 damage to target player or planeswalker and each creature that player or that " +
        "planeswalker's controller controls."

    spell {
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature, player = Player.ControllerOf("the target", t))
            run(Effects.DealDamage(4, t))
            run(Effects.ForEachInCollection(creatures, Effects.DealDamage(4, EffectTarget.IterationEntity)))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "81"
        artist = "Donato Giancola"
        flavorText = "\"I hear the roaring of a wave whose waters are red and whose mists are black.\"\n—Oracle *en*-Vec"
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e069d90a-e7d9-4967-a872-0dd8a0a9934a.jpg?1783946557"
    }
}
