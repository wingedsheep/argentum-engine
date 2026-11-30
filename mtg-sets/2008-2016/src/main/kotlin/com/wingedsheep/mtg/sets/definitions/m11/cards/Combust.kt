package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Combust — Magic 2011 #130
 * {1}{R} · Instant
 *
 * This spell can't be countered.
 * Combust deals 5 damage to target white or blue creature. The damage can't be prevented.
 */
val Combust = card("Combust") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "This spell can't be countered.\n" +
        "Combust deals 5 damage to target white or blue creature. The damage can't be prevented."

    cantBeCountered = true

    spell {
        val t = target(TargetFilter(GameObjectFilter.Creature.withAnyColor(Color.WHITE, Color.BLUE)))
        effect = Effects.DealDamage(5, t, cantBePrevented = true)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "130"
        artist = "Jaime Jones"
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cf23a422-25a7-4c8a-9cff-24563ec20ea7.jpg?1783941808"
        ruling("2010-08-15", "Combust can be targeted by spells and abilities that try to counter it (such as Cancel). Those spells and abilities will resolve, but the part of their effect that would counter Combust won't do anything. Any other effects those spells and abilities have will work as normal.")
        ruling("2010-08-15", "Damage prevention shields (including those created before Combust was cast) don't have any effect on the damage dealt by Combust. If such a prevention effect has an additional effect, the additional effect will still work (if possible).")
        ruling("2010-08-15", "Effects that replace or redirect damage without using the word \"prevent\" aren't affected by Combust; they'll work as normal.")
    }
}
