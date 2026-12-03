package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Pistus Strike — Mirrodin Besieged #86
 * {2}{G} · Instant
 *
 * Destroy target creature with flying. Its controller gets a poison counter.
 *
 * The Aerial Predation target ("with flying" read off projected keywords) followed by the Death Bomb /
 * Assassin's Strike "its controller" rider: [EffectTarget.TargetController] resolves the destroyed
 * creature's controller, so the poison counter lands even when the creature regenerates or is
 * indestructible.
 */
val PistusStrike = card("Pistus Strike") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Destroy target creature with flying. Its controller gets a poison counter."

    spell {
        val creature = target(TargetFilter.Creature.withKeyword(Keyword.FLYING))
        effect = Effects.Destroy(creature) then
            Effects.AddCounters(CounterType.POISON, 1, EffectTarget.TargetController)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "86"
        artist = "Jaime Jones"
        flavorText = "\"Even a nuisance such as the pistus fly has a purpose in our new world.\"\n—Glissa"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1a2918d6-50f7-4bc1-aef2-930a5c84be8d.jpg?1783941374"
        ruling(
            "2013-07-01",
            "If the creature with flying regenerates or has indestructible, its controller will still get " +
                "a poison counter."
        )
    }
}
