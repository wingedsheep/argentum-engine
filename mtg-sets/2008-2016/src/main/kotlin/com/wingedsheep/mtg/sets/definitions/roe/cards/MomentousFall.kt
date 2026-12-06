package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Momentous Fall — Rise of the Eldrazi #197 (canonical printing)
 * {2}{G}{G} · Instant
 *
 * As an additional cost to cast this spell, sacrifice a creature.
 * You draw cards equal to the sacrificed creature's power, then you gain life equal to its toughness.
 *
 * Power and toughness are last-known information: both read the projected snapshot taken as the
 * sacrifice cost was paid.
 */
val MomentousFall = card("Momentous Fall") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, sacrifice a creature.\n" +
        "You draw cards equal to the sacrificed creature's power, then you gain life equal to its toughness."

    additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Creature))

    spell {
        effect = Effects.DrawCards(DynamicAmounts.sacrificedPower()) then
            Effects.GainLife(DynamicAmounts.sacrificedToughness(), EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "197"
        artist = "Tomasz Jedruszek"
        flavorText = "It wasn't long until the elves had developed a use for every part of the Eldrazi."
        imageUri = "https://cards.scryfall.io/normal/front/0/2/0271550a-0610-4e21-849a-f29547a77bdc.jpg?1783941962"
        ruling("2010-06-15", "The sacrificed creature's last known existence on the battlefield is checked to determine its power and its toughness.")
        ruling("2013-04-15", "You must sacrifice exactly one creature to cast this spell; you cannot cast it without sacrificing a creature, and you cannot sacrifice additional creatures.")
        ruling("2013-04-15", "Players can only respond once this spell has been cast and all its costs have been paid. No one can try to destroy the creature you sacrificed to prevent you from casting this spell.")
    }
}
