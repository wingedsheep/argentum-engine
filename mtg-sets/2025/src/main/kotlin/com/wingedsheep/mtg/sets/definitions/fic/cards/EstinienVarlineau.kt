package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EstinienVarlineau = card("Estinien Varlineau") {
    manaCost = "{2}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Legendary Creature — Elf Warrior"
    power = 3
    toughness = 3
    oracleText = "Whenever you cast a noncreature spell, put a +1/+1 counter on Estinien Varlineau. It gains flying " +
        "until end of turn.\n" +
        "At the beginning of your second main phase, you draw X cards and lose X life, where X is the " +
        "number of your opponents who were dealt combat damage by Estinien Varlineau or a Dragon this turn."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Noncreature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.POSTCOMBAT_MAIN)
        val opponentsHit = DynamicAmounts.countPlayersWith(
            Player.EachOpponent,
            Conditions.PlayerWasDealtCombatDamageThisTurnBy(
                GameObjectFilter.Any.sourceItself() or GameObjectFilter.Any.withSubtype("Dragon"),
                player = Player.Candidate
            )
        )
        effect = Effects.DrawCards(opponentsHit) then
            Effects.LoseLife(opponentsHit, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "82"
        artist = "Fang Xinyu"
        imageUri = "https://cards.scryfall.io/normal/front/7/8/7812c768-8417-4689-9a51-f577c1cf5dc0.jpg?1783906346"
        ruling("2025-06-06", "Estinien Varlineau's first ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered or otherwise leaves the stack.")
    }
}
