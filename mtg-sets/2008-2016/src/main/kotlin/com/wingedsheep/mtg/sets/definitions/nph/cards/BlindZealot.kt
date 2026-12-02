package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Blind Zealot — New Phyrexia #52
 * {1}{B}{B} · Creature — Phyrexian Human Cleric · 2/2
 *
 * The target is chosen as the trigger goes on the stack; the sacrifice is chosen on resolution.
 * "If you do" gates on the sacrifice actually happening ([SuccessCriterion.PermanentsSacrificed]):
 * a Zealot that has left the battlefield can't be sacrificed, so nothing is destroyed.
 */
val BlindZealot = card("Blind Zealot") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Human Cleric"
    power = 2
    toughness = 2
    oracleText = "Intimidate (This creature can't be blocked except by artifact creatures and/or creatures that share a color with it.)\n" +
        "Whenever this creature deals combat damage to a player, you may sacrifice it. If you do, destroy target creature that player controls."

    keywords(Keyword.INTIMIDATE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val creature = target(TargetFilter(GameObjectFilter.Creature.controlledByTriggeringPlayer()))
        effect = Effects.May(
            Effects.IfYouDo(
                action = Effects.SacrificeTarget(EffectTarget.Self),
                then = Effects.Destroy(creature),
                successCriterion = SuccessCriterion.PermanentsSacrificed,
            )
        )
        description = "Whenever this creature deals combat damage to a player, you may sacrifice it. " +
            "If you do, destroy target creature that player controls."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "52"
        artist = "Jana Schirmer & Johannes Voss"
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9bd04df1-5131-455d-b497-fcce4f9af552.jpg?1783941315"
        ruling("2011-06-01", "You’ll choose the target creature when the ability goes on the stack. You’ll choose whether or not to sacrifice Blind Zealot when the ability resolves.")
    }
}
