package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BloodFrenzy = card("Blood Frenzy") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Cast this spell only before the combat damage step.\n" +
        "Target attacking or blocking creature gets +4/+0 until end of turn. Destroy that creature at the " +
        "beginning of the next end step."

    spell {
        castOnlyIf(
            Conditions.IsInStep(
                Step.UPKEEP, Step.DRAW, Step.PRECOMBAT_MAIN, Step.BEGIN_COMBAT,
                Step.DECLARE_ATTACKERS, Step.DECLARE_BLOCKERS, yoursOnly = false
            )
        )
        val creature = target(TargetFilter.Creature.attackingOrBlocking())
        effect = Effects.ModifyStats(4, 0, creature) then
            Effects.CreateDelayedTrigger(
                step = Step.END,
                watchedTarget = creature,
                effect = Effects.Destroy(EffectTarget.TriggeringEntity)
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "164"
        artist = "Paolo Parente"
        flavorText = "\"When Torahn bellows, none survive—not even the warrior whose horns he rides.\"\n—Talruum adage"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06f39d83-e1ea-45c9-8181-2a2b6e5148da.jpg?1783946633"
    }
}
