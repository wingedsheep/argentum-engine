package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Burrenton Bombardier
 * {2}{W}
 * Creature — Kithkin Soldier
 * 2/2
 *
 * Flying
 * Reinforce 2—{2}{W} ({2}{W}, Discard this card: Put two +1/+1 counters on target creature.)
 */
val BurrentonBombardier = card("Burrenton Bombardier") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kithkin Soldier"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Reinforce 2—{2}{W} ({2}{W}, Discard this card: Put two +1/+1 counters on target creature.)"

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{W}"), Costs.DiscardSelf)
        activateFromZone = Zone.HAND
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, t)
        description = "Reinforce 2—{2}{W}: Put two +1/+1 counters on target creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "3"
        artist = "Ron Spencer"
        flavorText = "The flasks provide ballast, a means of steering, and—with a little luck—a way to deliver ward-spells to cohorts below."
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9bb44500-0c07-4fb6-9525-ab41621be1b0.jpg?1783942807"
    }
}
