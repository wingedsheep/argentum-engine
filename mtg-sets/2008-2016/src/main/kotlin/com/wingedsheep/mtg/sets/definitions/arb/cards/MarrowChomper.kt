package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDevour
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

/**
 * Marrow Chomper
 * {3}{B}{G}
 * Creature — Zombie Lizard
 * 3/3
 * Devour 2 (As this creature enters, you may sacrifice any number of creatures. It enters with
 * twice that many +1/+1 counters on it.)
 * When this creature enters, you gain 2 life for each creature it devoured.
 *
 * "Each creature it devoured" is [EntityNumericProperty.DevouredCount] on the Chomper itself
 * (CR 702.82b) — the number sacrificed to its devour, not its counters, so a Hardened Scales
 * doesn't inflate the life gain.
 */
val MarrowChomper = card("Marrow Chomper") {
    manaCost = "{3}{B}{G}"
    typeLine = "Creature — Zombie Lizard"
    power = 3
    toughness = 3
    oracleText = "Devour 2 (As this creature enters, you may sacrifice any number of creatures. It enters with twice that many +1/+1 counters on it.)\n" +
        "When this creature enters, you gain 2 life for each creature it devoured."

    keywords(Keyword.DEVOUR)
    keywordAbility(KeywordAbility.devour(2))

    replacementEffect(EntersWithDevour(multiplier = 2))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.GainLife(
            DynamicAmounts.propertyOf(EffectTarget.Self, EntityNumericProperty.DevouredCount()) * 2
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "93"
        artist = "Lars Grant-West"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d31a32e7-e709-4524-8752-ad0ec8c77fde.jpg?1783942421"
    }
}
