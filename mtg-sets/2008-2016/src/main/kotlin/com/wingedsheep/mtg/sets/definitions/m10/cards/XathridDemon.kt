package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Xathrid Demon — Magic 2010 #122 (canonical printing)
 * {3}{B}{B}{B} · Creature — Demon · 7/7
 *
 * Flying, trample
 * At the beginning of your upkeep, sacrifice a creature other than this creature, then each
 * opponent loses life equal to the sacrificed creature's power. If you can't sacrifice a creature,
 * tap this creature and you lose 7 life.
 *
 * The "if you can't" fork is the Lord of the Pit shape: the sacrifice is mandatory when it is
 * possible, and the penalty is for having sacrificed nothing. The drain is the Disciple of Bolas shape —
 * [DynamicAmounts.totalPowerSacrificedThisWay] reads the sacrificed creature's last-known power.
 */
val XathridDemon = card("Xathrid Demon") {
    manaCost = "{3}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon"
    power = 7
    toughness = 7
    oracleText = "Flying, trample\n" +
        "At the beginning of your upkeep, sacrifice a creature other than this creature, then each " +
        "opponent loses life equal to the sacrificed creature's power. If you can't sacrifice a " +
        "creature, tap this creature and you lose 7 life."

    keywords(Keyword.FLYING, Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.IfYouDo(
            action = Effects.SacrificeOwn(GameObjectFilter.Creature, excludeSource = true),
            then = Effects.LoseLife(
                DynamicAmounts.totalPowerSacrificedThisWay(),
                EffectTarget.PlayerRef(Player.EachOpponent)
            ),
            otherwise = Effects.Tap(EffectTarget.Self) then
                Effects.LoseLife(7, EffectTarget.Controller),
            successCriterion = SuccessCriterion.PermanentsSacrificed,
        )
        description = "At the beginning of your upkeep, sacrifice a creature other than this creature, then each " +
            "opponent loses life equal to the sacrificed creature's power. If you can't sacrifice a " +
            "creature, tap this creature and you lose 7 life."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "122"
        artist = "Wayne Reynolds"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/059e8ead-f295-4ca7-a309-6768e6e765cf.jpg?1783942376"
    }
}
