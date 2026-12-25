package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.LegendRuleDoesNotApplyTo
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CadricSoulKindler = card("Cadric, Soul Kindler") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Dwarf Wizard"
    power = 4
    toughness = 3
    oracleText = "The \"legend rule\" doesn't apply to tokens you control.\n" +
        "Whenever another nontoken legendary permanent you control enters, you may pay {1}. If you do, " +
        "create a token that's a copy of it. That token gains haste. Sacrifice it at the beginning of the " +
        "next end step."

    staticAbility {
        ability = LegendRuleDoesNotApplyTo(GameObjectFilter.Permanent.token().youControl())
    }

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Permanent.legendary().nontoken().youControl()).enters()
        effect = Effects.MayPay(ManaCost.parse("{1}"), Effects.CreateTokenCopyOfTarget(
            EffectTarget.TriggeringEntity, sacrificeAtStep = Step.END
        ) then Effects.ForEachInCollection(
            CollectionSlot.CreatedTokens, Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity, Duration.Permanent)
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Joseph Weston"
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f82f8cab-5039-4e3a-a2ba-cbf829db80ed.jpg?1783921474"
        ruling("2022-09-09", "The token copies exactly what is printed on the permanent and nothing else (unless that creature is copying something else or is a token; see below). It doesn’t copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and/or Equipment attached to it, or any non-copy effects that changed its power, toughness, types, color, and so on.")
        ruling("2022-09-09", "If the copied permanent is copying something else, the token enters the battlefield as whatever that permanent is copying.")
        ruling("2022-09-09", "If the legendary permanent that entered the battlefield is no longer on the battlefield, no longer under the same player’s control, or no longer legendary when the triggered ability resolves, the ability’s controller may still pay {1} to copy it. If it’s no longer on the battlefield, use its copiable characteristics as it last existed on the battlefield to determine the characteristics of the token copy.")
        ruling("2022-09-09", "Any enters-the-battlefield abilities of the copied permanent will trigger when the token enters the battlefield. Any “As [this permanent] enters the battlefield” or “[This permanent] enters the battlefield with” abilities of the copied permanent will also work.")
        ruling("2022-09-09", "If, while you control Cadric, Soul Kindler, you also control a token legendary permanent and a single nontoken legendary permanent with the same name, the legend rule will not cause you to put either one into your graveyard.")
        ruling("2022-09-09", "If the copied permanent has {X} in its mana cost, X is 0.")
        ruling("2022-09-09", "If, while you control Cadric, Soul Kindler, you also control more than one nontoken legendary permanent with the same name and at least one token legendary permanent with that name, the legend rule applies to only the nontoken permanents. You must choose one of the nontoken permanents to keep and put the rest of the nontoken permanents with that name into your graveyard. You may not choose one of the token permanents and you may not put any of the tokens into your graveyard this way.")
    }
}
