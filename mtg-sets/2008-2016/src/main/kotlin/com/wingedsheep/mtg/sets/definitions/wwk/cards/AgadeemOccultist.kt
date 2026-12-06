package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Agadeem Occultist
 * {2}{B}
 * Creature — Human Shaman Ally
 * 0/2
 * {T}: Put target creature card from an opponent's graveyard onto the battlefield under your control
 * if its mana value is less than or equal to the number of Allies you control.
 *
 * Any creature card in an opponent's graveyard is a legal target; the mana-value check happens on
 * resolution (per the 2010-03-01 ruling), against the Allies you control then — Ashen Powder's move
 * gated by `If(manaValueOf(target) <= Ally count)`, the count read the way Halimar Excavator reads it.
 */
val AgadeemOccultist = card("Agadeem Occultist") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Shaman Ally"
    power = 0
    toughness = 2
    oracleText = "{T}: Put target creature card from an opponent's graveyard onto the battlefield under " +
        "your control if its mana value is less than or equal to the number of Allies you control."

    activatedAbility {
        cost = Costs.Tap
        val creatureCard = target(TargetFilter(GameObjectFilter.Creature.ownedByOpponent(), zone = Zone.GRAVEYARD))
        effect = Effects.If(
            Conditions.CompareAmounts(
                DynamicAmounts.manaValueOf(creatureCard),
                ComparisonOperator.LTE,
                DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Ally")).count(),
            ),
            Effects.PutOntoBattlefieldUnderYourControl(creatureCard),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "Vance Kovacs"
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c592ef76-d612-4cfe-b906-0e63c44d36f8.jpg?1783942058"
        ruling(
            "2010-03-01",
            "You may target any creature card in an opponent's graveyard with Agadeem Occultist's ability. " +
                "You check whether the targeted card's mana value is less than or equal to the number of " +
                "Allies you control when the ability resolves. If you control too few Allies at that point, " +
                "the ability does nothing.",
        )
    }
}
