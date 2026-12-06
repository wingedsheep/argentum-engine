package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Vampire Lacerator
 * {B}
 * Creature — Vampire Warrior
 * 2/2
 * At the beginning of your upkeep, you lose 1 life unless an opponent has 10 or less life.
 *
 * "Unless" is not an intervening-if: the ability always triggers, and the opponents' life totals
 * are checked only as it resolves (see ruling) — so the test sits in an [Effects.If] on the
 * effect, not in `interveningIf`.
 */
val VampireLacerator = card("Vampire Lacerator") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Warrior"
    power = 2
    toughness = 2
    oracleText = "At the beginning of your upkeep, you lose 1 life unless an opponent has 10 or less life."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.If(
            condition = Conditions.Not(Conditions.AnOpponentLifeAtMost(10)),
            then = Effects.LoseLife(1, EffectTarget.Controller),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "115"
        artist = "Steve Argyle"
        flavorText = "The lacerators cut themselves before each hunt. They must feed before the sun rises or " +
            "bleed to death."
        imageUri = "https://cards.scryfall.io/normal/front/1/1/114eca6c-76de-4b87-8174-78e2d17ad0e3.jpg?1783942148"
        ruling(
            "2018-03-16",
            "Whether an opponent has 10 or less life is checked only as Vampire Lacerator's ability resolves.",
        )
    }
}
