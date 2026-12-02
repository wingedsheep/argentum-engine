package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Ichor Explosion — New Phyrexia #64
 * {5}{B}{B} · Sorcery
 *
 * X is the sacrificed creature's last-known power, counters and pumps included; a negative power
 * counts as 0.
 */
val IchorExplosion = card("Ichor Explosion") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, sacrifice a creature.\n" +
        "All creatures get -X/-X until end of turn, where X is the sacrificed creature's power."

    additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Creature))

    spell {
        val x = DynamicAmounts.nonNegative(DynamicAmounts.sacrificedPower())
        effect = Patterns.Group.modifyStatsForAll(
            power = -x,
            toughness = -x,
            filter = GroupFilter.AllCreatures,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "64"
        artist = "James Ryman"
        flavorText = "The first explosion that didn't excite goblins."
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b207e2f-4604-43c5-bb35-a877e35ddd81.jpg?1783941313"
        ruling("2013-04-15", "You must sacrifice exactly one creature to cast this spell; you cannot cast it without sacrificing a creature, and you cannot sacrifice additional creatures.")
        ruling("2013-04-15", "Players can only respond once this spell has been cast and all its costs have been paid. No one can try to destroy the creature you sacrificed to prevent you from casting this spell.")
        ruling("2011-06-01", "X is the power of the sacrificed creature as it last existed on the battlefield.")
    }
}
