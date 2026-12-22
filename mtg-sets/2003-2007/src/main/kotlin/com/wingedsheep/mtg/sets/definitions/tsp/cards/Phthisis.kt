package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Phthisis — Time Spiral #122
 * {3}{B}{B}{B}{B} · Sorcery · Uncommon
 *
 * Destroy target creature. Its controller loses life equal to its power plus its toughness.
 * Suspend 5—{1}{B}
 *
 * The total is stored before the destroy, which is the creature as it last existed on the
 * battlefield and equally right for one that survives (indestructible, regenerated). The loss
 * itself comes after, in printed order, so a dying Platinum Emperion no longer protects its
 * controller. A negative power counts in the sum. The loss is gated on
 * a positive total because a `LoseLife` of zero would still mark the player as having lost life
 * this turn.
 */
val Phthisis = card("Phthisis") {
    manaCost = "{3}{B}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy target creature. Its controller loses life equal to its power plus its toughness.\n" +
        "Suspend 5—{1}{B} (Rather than cast this card from your hand, you may pay {1}{B} and exile it with five time counters on it. At the beginning of your upkeep, remove a time counter. When the last is removed, you may cast it without paying its mana cost.)"

    keywordAbility(KeywordAbility.suspend("{1}{B}", 5))

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val total = storeNumber(
                DynamicAmounts.powerOf(creature) + DynamicAmounts.toughnessOf(creature)
            )
            run(Effects.Destroy(creature))
            run(
                Effects.If(
                    Conditions.CompareAmounts(total.amount, ComparisonOperator.GT, DynamicAmounts.fixed(0)),
                    then = Effects.LoseLife(total.amount, EffectTarget.TargetController)
                )
            )
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "122"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9ba55f16-a37c-4caa-9417-227a06cf4061.jpg?1783943230"
        ruling("2021-03-19", "If the creature's power is negative, you still add its power and toughness to determine how much life is lost. If that total is negative, its controller doesn't gain or lose any life. For example, Phthisis destroying a -1/3 creature would cause a loss of 2 life. Pthisis destroying a -4/3 creature would cause no loss of life.")
        ruling("2021-03-19", "If the target creature is an illegal target by the time Phthisis tries to resolve, the spell doesn't resolve. No player loses life. If the target is legal but not destroyed (most likely because it has indestructible), its controller does lose life.")
    }
}
