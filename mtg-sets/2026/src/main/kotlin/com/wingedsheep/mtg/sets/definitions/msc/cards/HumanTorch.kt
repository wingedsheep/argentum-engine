package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HumanTorch = card("Human Torch") {
    manaCost = "{3}{R}"
    colorIdentity = "WURG"
    typeLine = "Legendary Creature — Human Hero"
    power = 3
    toughness = 2
    oracleText = "At the beginning of combat on your turn, if you've cast a noncreature spell this turn, Human " +
        "Torch gains flying, double strike, and haste until end of turn.\n" +
        "Whenever Human Torch attacks, you may pay {R}{G}{W}{U}. If you do, until end of turn, whenever he " +
        "deals combat damage to an opponent, he deals that much damage to each other opponent."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        interveningIf = Conditions.YouCastSpellsThisTurn(1, GameObjectFilter.Noncreature)
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.DOUBLE_STRIKE, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.HASTE, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.MayPay(
            ManaCost.parse("{R}{G}{W}{U}"),
            Effects.CreateDelayedTrigger(
                trigger = Triggers.a(GameObjectFilter.Any.sourceItself()).dealsCombatDamage(Recipient.Opponent),
                watchedTarget = EffectTarget.Self,
                effect = Effects.ForEachPlayer(Player.EachOpponent, Effects.If(
                    Conditions.Not(Conditions.TriggeringPlayerIs(Player.You)),
                    Effects.DealDamage(
                        DynamicAmounts.triggerDamageAmount(), EffectTarget.Controller,
                        damageSource = EffectTarget.DamageSource
                    )
                ))
            )
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "3"
        artist = "Vilhelmas Banys"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf7b63ef-c7b4-4001-b64a-c7443f5268ba.jpg?1783903303"
    }
}
