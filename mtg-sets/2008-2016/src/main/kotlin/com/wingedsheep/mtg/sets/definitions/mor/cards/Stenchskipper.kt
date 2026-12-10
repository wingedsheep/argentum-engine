package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

/**
 * Stenchskipper — Morningtide #79
 * {3}{B} · Creature — Elemental · 6/5
 *
 * Flying
 * At the beginning of the end step, if you control no Goblins, sacrifice this creature.
 *
 * Every end step (not just yours), with "if you control no Goblins" as an intervening-if — checked
 * both when it would trigger and on resolution (ruling), the Glimmervoid shape.
 */
val Stenchskipper = card("Stenchskipper") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Elemental"
    power = 6
    toughness = 5
    oracleText = "Flying\n" +
        "At the beginning of the end step, if you control no Goblins, sacrifice this creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.YouControl(
            GameObjectFilter.Permanent.withSubtype(Subtype.GOBLIN),
            negate = true,
        )
        effect = SacrificeSelfEffect
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "79"
        artist = "Howard Lyon"
        flavorText = "\"Many believe it to be the manifestation of all that is vile about the boggarts. " +
            "I believe it should be avoided—from upwind, if possible.\"\n—Cenn Deagan"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c376fd5f-596a-4208-b173-0b2e5165f2e9.jpg?1783942788"
        ruling(
            "2008-04-01",
            "This ability checks whether you control any Goblins twice each turn: once when the " +
                "ability would trigger, and once when it resolves. If you control any Goblins at either " +
                "time, you won't sacrifice Stenchskipper. (If you control any Goblins at the time the " +
                "ability would trigger, it doesn't trigger at all.)"
        )
    }
}
