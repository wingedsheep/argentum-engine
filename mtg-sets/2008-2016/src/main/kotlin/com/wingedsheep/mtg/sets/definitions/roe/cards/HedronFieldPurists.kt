package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Hedron-Field Purists
 * {2}{W}
 * Creature — Human Cleric
 * 0/3
 *
 * Level up {2}{W} ({2}{W}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 1-4 — 1/4, If a source would deal damage to you or a creature you control, prevent 1 of
 * that damage.
 * LEVEL 5+ — 2/5, If a source would deal damage to you or a creature you control, prevent 2 of
 * that damage.
 *
 * The prevention lines are continuous [PreventDamage] replacements (Sphere of Purity's shape with
 * the recipient widened to "you or a creature you control"), not statics, so they sit outside the
 * striation blocks and carry the striation's level gate in [PreventDamage.restrictions] instead —
 * the same `SourceCounterCountAtLeast/AtMost(LEVEL, …)` conditions `levelStriation` builds. The
 * restrictions are evaluated live against the Purists each time damage would be dealt, so a level
 * gained or lost takes effect immediately.
 */
val HedronFieldPurists = card("Hedron-Field Purists") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    oracleText = "Level up {2}{W} ({2}{W}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 1-4\n1/4\nIf a source would deal damage to you or a creature you control, prevent 1 of that damage.\n" +
        "LEVEL 5+\n2/5\nIf a source would deal damage to you or a creature you control, prevent 2 of that damage."
    power = 0
    toughness = 3

    levelUp("{2}{W}")
    levelStriation(1, 4, power = 1, toughness = 4)
    levelStriation(5, power = 2, toughness = 5)

    val youOrYourCreatures = EventPattern.DamageEvent(
        recipient = Recipient.AnyOf(listOf(Recipient.You, Recipient.CreatureYouControl))
    )
    replacementEffect(
        PreventDamage(
            amount = DynamicAmounts.fixed(1),
            restrictions = listOf(
                Conditions.SourceCounterCountAtLeast(CounterType.LEVEL, 1),
                Conditions.SourceCounterCountAtMost(CounterType.LEVEL, 4),
            ),
            appliesTo = youOrYourCreatures
        )
    )
    replacementEffect(
        PreventDamage(
            amount = DynamicAmounts.fixed(2),
            restrictions = listOf(Conditions.SourceCounterCountAtLeast(CounterType.LEVEL, 5)),
            appliesTo = youOrYourCreatures
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Scott Chou"
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c48e9f90-4b13-4281-943c-126be4ff1ce0.jpg?1783942008"
    }
}
