package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sulfurous Blast — Time Spiral #180
 * {2}{R}{R}
 * Instant
 * Sulfurous Blast deals 2 damage to each creature and each player. If you cast this spell during
 * your main phase, Sulfurous Blast deals 3 damage to each creature and each player instead.
 *
 * [Conditions.YouCastIt] excludes copies (never cast), and [Conditions.IsYourMainPhase] reads the
 * cast-time phase, since a phase only ends with an empty stack. The check wraps both sweeps rather
 * than sitting in the damage amount: [Effects.ForEachPlayer] rebinds "you" to each player in turn.
 */
val SulfurousBlast = card("Sulfurous Blast") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Sulfurous Blast deals 2 damage to each creature and each player. If you cast this spell " +
        "during your main phase, Sulfurous Blast deals 3 damage to each creature and each player instead."

    fun damageToCreaturesAndPlayers(amount: Int): Effect =
        Effects.ForEachInGroup(
            GroupFilter.AllCreatures,
            Effects.DealDamage(amount, EffectTarget.IterationEntity),
        ) then
            Effects.ForEachPlayer(Player.Each, Effects.DealDamage(amount, EffectTarget.Controller))

    spell {
        effect = Effects.If(
            condition = Conditions.All(Conditions.YouCastIt(), Conditions.IsYourMainPhase),
            then = damageToCreaturesAndPlayers(3),
            otherwise = damageToCreaturesAndPlayers(2),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "180"
        artist = "Jeff Miracola"
        flavorText = "The Keldons used the toxic vents in the cracked earth to bolster their home's defenses."
        imageUri = "https://cards.scryfall.io/normal/front/6/7/67511e0e-be09-4f4e-9949-b9ecbdc7f536.jpg?1783943215"
    }
}
