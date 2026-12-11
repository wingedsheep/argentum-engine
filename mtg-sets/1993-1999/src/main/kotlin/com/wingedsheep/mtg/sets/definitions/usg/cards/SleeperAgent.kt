package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sleeper Agent — Urza's Saga #159
 * {B} · Creature — Phyrexian Minion · 3/3
 *
 * When this creature enters, target opponent gains control of it.
 * At the beginning of your upkeep, this creature deals 2 damage to you.
 *
 * "You" is always the current controller, so once donated it pings its new owner-in-practice
 * each of their upkeeps.
 */
val SleeperAgent = card("Sleeper Agent") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Minion"
    oracleText = "When this creature enters, target opponent gains control of it.\n" +
        "At the beginning of your upkeep, this creature deals 2 damage to you."
    power = 3
    toughness = 3

    triggeredAbility {
        trigger = Triggers.self.enters()
        val opponent = target(Targets.Opponent)
        effect = Effects.GiveControl(
            permanent = EffectTarget.Self,
            newController = opponent,
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.DealDamage(2, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "159"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b1b2c4bd-2397-4ebd-b4fb-3b3e9c6c7dec.jpg?1783946338"
        ruling(
            "2004-10-04",
            "This card is a bit weird. When it enters under your control, you give control of it to an " +
                "opponent. After that it damages them each turn because the \"you\" on the card means its controller.",
        )
    }
}
