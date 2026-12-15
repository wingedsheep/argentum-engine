package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Fatal Frenzy
 * {2}{R}
 * Instant
 *
 * Until end of turn, target creature you control gains trample and gets +X/+0, where X is its
 * power. Sacrifice it at the beginning of the next end step.
 *
 * Berserk's pump: X is read once, on resolution, off the creature's current power, so a later pump
 * doesn't re-double it. Lowland Oaf's sacrifice: the delayed trigger bakes the targeted creature
 * into a concrete entity id when it's scheduled. `SacrificeTarget` only sacrifices a permanent the
 * trigger's controller still controls, which is the ruling: a creature that changed control
 * before the end step isn't sacrificed.
 */
val FatalFrenzy = card("Fatal Frenzy") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Until end of turn, target creature you control gains trample and gets +X/+0, where X is its power. " +
        "Sacrifice it at the beginning of the next end step."

    spell {
        val creature = target(TargetFilter.Creature.youControl())
        effect = Effects.GrantKeyword(Keyword.TRAMPLE, creature) then
            Effects.ModifyStats(DynamicAmounts.powerOf(creature), DynamicAmounts.fixed(0), creature) then
            Effects.CreateDelayedTrigger(
                step = Step.END,
                effect = Effects.SacrificeTarget(creature)
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "98"
        artist = "Steve Ellis"
        flavorText = "\"I hope to have such a death—lying in triumph upon the broken bodies of those who slew me.\"\n" +
            "—Radha, Keldon warlord"
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4e2fe87d-e886-4e30-8ff2-3886199f0461.jpg?1783943148"
        ruling("2007-02-01", "If you don’t control the affected creature at end of turn, it isn’t sacrificed.")
    }
}
