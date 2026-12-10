package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Burrenton Shield-Bearers — Morningtide #4
 * {4}{W} · Creature — Kithkin Soldier · 3/3
 *
 * Whenever this creature attacks, target creature gets +0/+3 until end of turn.
 */
val BurrentonShieldBearers = card("Burrenton Shield-Bearers") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kithkin Soldier"
    power = 3
    toughness = 3
    oracleText = "Whenever this creature attacks, target creature gets +0/+3 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(0, 3, creature)
        description = "Whenever this creature attacks, target creature gets +0/+3 until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "4"
        artist = "Daren Bader"
        flavorText = "Soul and bones, kithkin are woven into their clans. They fight fiercely and without " +
            "self-interest."
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1afc1033-0004-43c1-9341-c5ed0b0048f2.jpg"
    }
}
