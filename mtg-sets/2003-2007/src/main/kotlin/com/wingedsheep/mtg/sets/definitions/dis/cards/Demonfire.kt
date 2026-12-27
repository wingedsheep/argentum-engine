package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Demonfire = card("Demonfire") {
    manaCost = "{X}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Demonfire deals X damage to any target. If a creature dealt damage this way would die this turn, " +
        "exile it instead.\n" +
        "Hellbent — If you have no cards in hand, this spell can't be countered and the damage can't be prevented."

    // Read whenever something tries to counter the spell; the damage half is read again at resolution.
    cantBeCounteredIf = Conditions.EmptyHand

    spell {
        val victim = target(Targets.Any)
        effect = Effects.Pipeline {
            val damaged = runStoringCollection {
                Effects.If(
                    condition = Conditions.EmptyHand,
                    then = Effects.DealDamage(
                        DynamicAmounts.xValue(), victim, cantBePrevented = true, storeDamagedAs = it
                    ),
                    otherwise = Effects.DealDamage(DynamicAmounts.xValue(), victim, storeDamagedAs = it)
                )
            }
            val creatures = filter(damaged, GameObjectFilter.Creature)
            run(Effects.ForEachInCollection(creatures, Effects.MarkExileOnDeath(EffectTarget.IterationEntity)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "60"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/af2ad333-722e-4d7e-972a-903c24068931.jpg?1783943425"
    }
}
