package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Mirran Spy
 * {2}{U}
 * Creature — Drone
 * 1/3
 * Flying
 * Whenever you cast an artifact spell, you may untap target creature.
 */
val MirranSpy = card("Mirran Spy") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Drone"
    power = 1
    toughness = 3
    oracleText = "Flying\nWhenever you cast an artifact spell, you may untap target creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Artifact)
        optional = true
        val t = target(TargetFilter.Creature)
        effect = Effects.Untap(t)
        description = "Whenever you cast an artifact spell, you may untap target creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "26"
        artist = "Dave Kendall"
        flavorText = "Accurate information is a precious commodity in times of war."
        imageUri = "https://cards.scryfall.io/normal/front/5/0/50e576ad-3e03-424c-8857-88ec8898a92e.jpg"
    }
}
