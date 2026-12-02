package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

// Summed over the linked pile: if the imprint resolved twice, X and Y are the totals (linked abilities).
private val exiledCreatureCards =
    DynamicAmounts.zone(Player.Each, Zone.EXILE, GameObjectFilter.Creature.exiledWithSource())

/**
 * Phyrexian Ingester — New Phyrexia #41
 * {6}{U} · Creature — Phyrexian Beast · Rare · 3/3
 *
 * Imprint — When this creature enters, you may exile target nontoken creature.
 * This creature gets +X/+Y, where X is the exiled creature card's power and Y is its toughness.
 */
val PhyrexianIngester = card("Phyrexian Ingester") {
    manaCost = "{6}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Phyrexian Beast"
    power = 3
    toughness = 3
    oracleText = "Imprint — When this creature enters, you may exile target nontoken creature.\n" +
        "This creature gets +X/+Y, where X is the exiled creature card's power and Y is its toughness."

    triggeredAbility {
        trigger = Triggers.self.enters()
        optional = true
        val creature = target(TargetFilter(GameObjectFilter.Creature.nontoken()))
        effect = Effects.ExileLinkedToSource(creature)
        description = "Imprint — When this creature enters, you may exile target nontoken creature."
    }

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = exiledCreatureCards.sumPower(),
            toughnessBonus = exiledCreatureCards.sumToughness()
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Chris Rahn"
        imageUri = "https://cards.scryfall.io/normal/front/3/7/376e9829-23eb-4b43-9ec7-246cb3156e95.jpg?1783941319"
        ruling(
            "2016-06-08",
            "Phyrexian Ingester will get bonuses based on the card's power and toughness in exile. " +
                "Counters, Auras, and Equipment it had on it before it was exiled won't add to those numbers."
        )
        ruling(
            "2016-06-08",
            "Abilities that define a creature's power and toughness apply while that card is in exile, " +
                "but abilities that add or subtract from it don't. For example, the ability of Battle " +
                "Squadron applies to determine Phyrexian Ingester's power and toughness, but the ability " +
                "of Werebear doesn't. Phyrexian Ingester's power and toughness are constantly updated if " +
                "the exiled card's power and/or toughness change."
        )
        ruling(
            "2016-06-08",
            "If the card in exile isn't a creature card (perhaps because it was a land that was " +
                "temporarily a creature while on the battlefield), Phyrexian Ingester doesn't get a bonus."
        )
    }
}
