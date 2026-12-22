package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Liege of the Pit — Time Spiral #113
 * {5}{B}{B}{B} · Creature — Demon · 7/7 · Rare
 *
 * Flying, trample
 * At the beginning of your upkeep, sacrifice a creature other than this creature. If you can't,
 * this creature deals 7 damage to you.
 * Morph {B}{B}{B}{B}
 *
 * The sacrifice is mandatory, so "if you can't" is exactly "nothing was sacrificed". Gating on
 * that outcome, rather than on controlling another creature, also deals the damage when the only
 * other creatures can't be sacrificed.
 */
val LiegeOfThePit = card("Liege of the Pit") {
    manaCost = "{5}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon"
    power = 7
    toughness = 7
    oracleText = "Flying, trample\n" +
        "At the beginning of your upkeep, sacrifice a creature other than this creature. If you " +
        "can't, this creature deals 7 damage to you.\n" +
        "Morph {B}{B}{B}{B} (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time for its morph cost.)"

    keywords(Keyword.FLYING, Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.IfYouDo(
            action = Effects.SacrificeOwn(GameObjectFilter.Creature, excludeSource = true),
            then = Effects.Nothing,
            otherwise = Effects.DealDamage(7, EffectTarget.Controller),
            successCriterion = SuccessCriterion.PermanentsSacrificed,
        )
        description = "At the beginning of your upkeep, sacrifice a creature other than this creature. " +
            "If you can't, this creature deals 7 damage to you."
    }

    morph = "{B}{B}{B}{B}"

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "113"
        artist = "Jeremy Jarvis"
        imageUri = "https://cards.scryfall.io/normal/front/5/2/52e7c608-d224-472b-8736-273874211f24.jpg?1783943233"
        ruling("2006-09-25", "You can't sacrifice Liege of the Pit to its own ability. You can sacrifice one Liege of the Pit to another Liege of the Pit.")
        ruling("2006-09-25", "If you have another creature on the battlefield when the ability resolves, you must sacrifice it. You can't choose to be dealt 7 damage instead.")
    }
}
