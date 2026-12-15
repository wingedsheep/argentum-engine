package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.conditions.SourceDealtDamageToPlayerThisTurn
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Dunerider Outlaw — Planar Chaos #86
 * {B}{B} · Creature — Human Rebel Rogue · 1/1 · Uncommon
 *
 * Protection from green
 * At the beginning of each end step, if this creature dealt damage to an opponent this turn,
 * put a +1/+1 counter on it.
 *
 * The colour-shifted Whirling Dervish. "An opponent" is existential over every opponent of the
 * current controller: `CountPlayersWith` rebinds `Player.You` to each opponent in turn, so
 * `SourceDealtDamageToPlayerThisTurn(Player.You)` asks whether the Outlaw dealt damage to *that*
 * opponent — at most one counter however many opponents were hit.
 */
val DuneriderOutlaw = card("Dunerider Outlaw") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Rebel Rogue"
    power = 1
    toughness = 1
    oracleText = "Protection from green\nAt the beginning of each end step, if this creature dealt " +
        "damage to an opponent this turn, put a +1/+1 counter on it."

    keywordAbility(KeywordAbility.Protection(ProtectionScope.Color(Color.GREEN)))

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.countPlayersWith(Player.EachOpponent, SourceDealtDamageToPlayerThisTurn(Player.You)),
            ComparisonOperator.GTE,
            1
        )
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "86"
        artist = "Alan Pollack"
        flavorText = "Tales of the outlaw's cruelty and might grew more embellished with each crime."
        imageUri = "https://cards.scryfall.io/normal/front/9/9/9965d9f9-0a7b-48bc-a6ab-d8b73c4550a8.jpg?1783943150"
        ruling("2021-03-19", "Dunerider Outlaw's triggered ability gives it at most one +1/+1 counter each turn, regardless of how many opponents were dealt damage beyond the first.")
        ruling("2021-03-19", "If Dunerider Outlaw dealt damage to an opponent who later left the game before that turn's end step, its ability still gives it a +1/+1 counter.")
        ruling("2021-03-19", "Dunerider Outlaw's triggered ability checks to see if it dealt damage during the turn to an opponent of its current controller. If it dealt damage to player A, then player A takes control of it, the ability doesn't trigger.")
    }
}
