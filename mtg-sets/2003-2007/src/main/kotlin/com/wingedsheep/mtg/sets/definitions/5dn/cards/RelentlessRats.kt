package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Relentless Rats — Fifth Dawn #58 (canonical printing)
 * {1}{B}{B} · Creature — Rat · 2/2 · Uncommon
 *
 * This creature gets +1/+1 for each other creature on the battlefield named Relentless Rats.
 * A deck can have any number of cards named Relentless Rats.
 *
 * The count spans every controller (Plague Rats' `Player.Each`), minus this creature. The deck
 * rule needs no flag: the deck validator reads "A deck can have any number of cards named X"
 * straight off the oracle text.
 */
val RelentlessRats = card("Relentless Rats") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Rat"
    power = 2
    toughness = 2
    oracleText = "This creature gets +1/+1 for each other creature on the battlefield named Relentless Rats.\n" +
        "A deck can have any number of cards named Relentless Rats."

    staticAbility {
        val others = DynamicAmounts.battlefield(
            Player.Each,
            GameObjectFilter.Creature.named("Relentless Rats"),
            excludeSelf = true
        ).count()
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = others,
            toughnessBonus = others
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "58"
        artist = "Thomas M. Baxa"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c9caf97-75c6-4e12-8724-1abe32212bef.jpg?1783944397"
        ruling(
            "2024-07-26",
            "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to one Relentless Rats may become lethal if another Relentless Rats leaves the battlefield during that turn."
        )
        ruling(
            "2024-07-26",
            "The last ability of Relentless Rats lets you ignore the \"four-of\" rule. It doesn't let you ignore format legality. For example, during a Bloomburrow Limited event, you can't add Relentless Rats from your personal collection."
        )
    }
}
