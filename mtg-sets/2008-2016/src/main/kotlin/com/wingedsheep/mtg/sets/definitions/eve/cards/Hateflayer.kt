package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Hateflayer
 * {5}{R}{R}
 * Creature — Elemental
 * 5/5
 * Wither (This deals damage to creatures in the form of -1/-1 counters.)
 * {2}{R}, {Q}: This creature deals damage equal to its power to any target. ({Q} is the untap symbol.)
 *
 * `{Q}` is [Costs.Untap]: Hateflayer must already be tapped (typically from attacking) to pay it.
 * Wither applies to the ability's damage too, so a creature it hits gets -1/-1 counters.
 */
val Hateflayer = card("Hateflayer") {
    manaCost = "{5}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 5
    toughness = 5
    oracleText = "Wither (This deals damage to creatures in the form of -1/-1 counters.)\n" +
        "{2}{R}, {Q}: This creature deals damage equal to its power to any target. ({Q} is the untap symbol.)"

    keywords(Keyword.WITHER)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{R}"), Costs.Untap)
        val victim = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.sourcePower(), victim)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "55"
        artist = "Thomas M. Baxa"
        flavorText = "It has no safe side."
        imageUri = "https://cards.scryfall.io/normal/front/3/8/38c26ba3-e325-433b-b653-4e80e737b54d.jpg"
    }
}
