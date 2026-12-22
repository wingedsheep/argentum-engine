package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sangrophage — Time Spiral #127
 * {B}{B} · Creature — Zombie · 3/3 · Common
 *
 * At the beginning of your upkeep, tap this creature unless you pay 2 life.
 *
 * The payment is offered whether or not Sangrophage is already tapped. A player who can't pay
 * 2 life (too little life, or a life total that can't change) isn't asked; the creature is tapped.
 */
val Sangrophage = card("Sangrophage") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 3
    toughness = 3
    oracleText = "At the beginning of your upkeep, tap this creature unless you pay 2 life."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.PayLife(2),
            suffer = Effects.Tap(EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "127"
        artist = "Pete Venters"
        flavorText = "The living is all it eats."
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab9abc52-76f6-4b1f-8602-2e5abdd23b6b.jpg?1783943228"
        ruling("2021-03-19", "You choose whether or not to pay 2 life as the triggered ability resolves. You can pay 2 life even if Sangrophage is already tapped. (Doing so won't cause Sangrophage to become untapped, however.)")
    }
}
