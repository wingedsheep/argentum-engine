package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Giant Ambush Beetle
 * {3}{B/G}{R}
 * Creature — Insect
 * 4/3
 * Haste
 * When this creature enters, you may have target creature block it this turn if able.
 *
 * Same optional forced-block trigger as Turntimber Basilisk (ZEN), keyed off entering instead of
 * landfall; the "you may" is decided on resolution per the 2009 ruling.
 */
val GiantAmbushBeetle = card("Giant Ambush Beetle") {
    manaCost = "{3}{B/G}{R}"
    colorIdentity = "BRG"
    typeLine = "Creature — Insect"
    power = 4
    toughness = 3
    oracleText = "Haste\nWhen this creature enters, you may have target creature block it this turn if able."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val creature = target(TargetFilter.Creature)
        optional = true
        effect = Effects.ForceBlock(creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "137"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0f6782d0-5399-4853-ae6f-0d05372dbf34.jpg?1783942409"
        ruling("2009-05-01", "You decide whether to have the targeted creature block Giant Ambush Beetle this turn if able at the time the \"enters\" ability resolves, not at the time Giant Ambush Beetle attacks.")
        ruling("2009-05-01", "Deciding to have the targeted creature block doesn't force you to attack with Giant Ambush Beetle that turn. If Giant Ambush Beetle doesn't attack, the targeted creature is free to block whichever creature its controller chooses, or block no creatures at all.")
        ruling("2009-05-01", "If you choose to have the targeted creature block but that creature isn't able to block Giant Ambush Beetle (for example, because the targeted creature can block only creatures with flying), the requirement to block does nothing. The targeted creature is free to block whichever creature its controller chooses, or block no creatures at all.")
        ruling("2009-05-01", "Tapped creatures, creatures that can't block as the result of an effect, creatures with unpaid costs to block (such as those from War Cadence), and creatures that aren't controlled by the defending player are exempt from effects that would require them to block. Such creatures can be targeted by Giant Ambush Beetle's ability, but the requirement to block does nothing.")
    }
}
