package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SparkshaperVisionary = card("Sparkshaper Visionary") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 0
    toughness = 5
    oracleText = "At the beginning of combat on your turn, choose any number of target planeswalkers you control. " +
        "Until end of turn, they become 3/3 blue Bird creatures with flying, hexproof, and \"Whenever this " +
        "creature deals combat damage to a player, scry 1.\" (They're no longer planeswalkers. Loyalty " +
        "abilities can still be activated.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        targets(TargetFilter.Planeswalker.youControl(), unlimited = true)
        effect = Effects.ForEachTarget(
            Effects.BecomeCreature(
                target = EffectTarget.ContextTarget(0),
                power = 3, toughness = 3,
                creatureTypes = setOf("Bird"), colors = setOf("Blue"),
                removeTypes = setOf("Planeswalker"),
                keywords = setOf(Keyword.FLYING, Keyword.HEXPROOF)
            ),
            Effects.GrantTriggeredAbility(
                grantedTriggeredAbility {
                    trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
                    effect = Effects.Scry(1)
                },
                EffectTarget.ContextTarget(0)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "726"
        artist = "Svetlin Velinov"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e941849-033b-499b-b691-6ad9250d9ecd.jpg?1783915484"
        ruling("2023-07-28", "A planeswalker that becomes a creature due to Sparkshaper Visionary's ability can't attack unless you've controlled it continuously since your turn began.")
        ruling("2023-07-28", "Once Sparkshaper Visionary's ability has resolved, each of the chosen planeswalkers are no longer planeswalkers for the rest of the turn. They don't lose any loyalty counters or abilities, and you can still activate their loyalty abilities if you haven't done so yet this turn. They don't lose loyalty if they're dealt damage while they're not planeswalkers.")
    }
}
