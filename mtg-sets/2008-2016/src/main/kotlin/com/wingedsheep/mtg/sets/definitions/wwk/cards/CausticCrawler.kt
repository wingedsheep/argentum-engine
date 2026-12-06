package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Caustic Crawler
 * {3}{B}{B}
 * Creature — Insect
 * 4/3
 * Landfall — Whenever a land you control enters, you may have target creature get -1/-1 until end of turn.
 *
 * The target is chosen when the trigger goes on the stack; "you may" is the resolution-time consent
 * gate around the -1/-1.
 */
val CausticCrawler = card("Caustic Crawler") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Insect"
    power = 4
    toughness = 3
    oracleText = "Landfall — Whenever a land you control enters, you may have target creature get -1/-1 until end of turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        val creature = target(TargetFilter.Creature)
        optional = true
        effect = Effects.ModifyStats(-1, -1, creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "54"
        artist = "Raymond Swanland"
        flavorText = "Novice explorers can mistake the acid-carved stone lairs for ancient ruins. " +
            "They rarely survive to learn better."
        imageUri = "https://cards.scryfall.io/normal/front/8/0/80076580-23f1-4008-ab91-9dad8c806cfa.jpg"
    }
}
