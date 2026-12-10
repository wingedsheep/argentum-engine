package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Traitor's Roar
 * {4}{B/R}
 * Sorcery
 *
 * Tap target untapped creature. It deals damage equal to its power to its controller.
 * Conspire (As you cast this spell, you may tap two untapped creatures you control that share a color with it. When you do, copy it and you may choose a new target for the copy.)
 *
 * Same shape as Backlash: the tapped creature is the damage source, and its power is read while it
 * is still on the battlefield. The "untapped" restriction is part of the target filter, so a conspire
 * copy that keeps the same target taps it first and the original then fizzles (see ruling).
 */
val TraitorsRoar = card("Traitor's Roar") {
    manaCost = "{4}{B/R}"
    colorIdentity = "BR"
    typeLine = "Sorcery"
    oracleText = "Tap target untapped creature. It deals damage equal to its power to its controller.\n" +
        "Conspire (As you cast this spell, you may tap two untapped creatures you control that share a color with it. When you do, copy it and you may choose a new target for the copy.)"

    keywordAbility(KeywordAbility.Conspire)

    spell {
        val creature = target(TargetFilter.UntappedCreature)
        effect = Effects.Tap(creature) then
            Effects.DealDamage(
                DynamicAmounts.powerOf(creature),
                EffectTarget.TargetController,
                damageSource = creature
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "200"
        artist = "Jim Pavelec"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/751e2700-6425-45b8-b026-8c78098f08b2.jpg?1783942724"
        ruling(
            "2008-05-01",
            "If you use conspire to copy Traitor's Roar, but you don't change its target, the copy will resolve just fine but the original doesn't resolve. That's because the copy will resolve first, and as part of its resolution, it will tap the targeted creature. Then, when the original Traitor's Roar tries to resolve, it will have an illegal target (since it must target an untapped creature)."
        )
    }
}
