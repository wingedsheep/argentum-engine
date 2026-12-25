package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DefilingDaemogoth = card("Defiling Daemogoth") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon"
    power = 5
    toughness = 4
    oracleText = "Menace\n" +
        "Whenever a creature you control deals combat damage to a player, you gain 1 life.\n" +
        "At the beginning of your end step, each opponent loses X life, where X is the amount of life you " +
        "gained this turn."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.GainLife(1)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.LoseLife(DynamicAmounts.lifeGainedThisTurn(), EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Quintin Gleim"
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2cde79eb-91c3-4a42-a2d3-e733e3b56846.jpg?1783903860"
        ruling("2026-03-20", "The value of X is calculated at the time Defiling Daemogoth's last ability resolves.")
    }
}
