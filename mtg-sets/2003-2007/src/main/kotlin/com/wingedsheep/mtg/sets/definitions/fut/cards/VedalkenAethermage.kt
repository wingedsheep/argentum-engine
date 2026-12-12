package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Vedalken Aethermage
 * {1}{U}
 * Creature — Vedalken Wizard
 * 1/2
 *
 * Flash (You may cast this spell any time you could cast an instant.)
 * When this creature enters, return target Sliver to its owner's hand.
 * Wizardcycling {3} ({3}, Discard this card: Search your library for a Wizard card, reveal it, put it into your hand, then shuffle.)
 *
 * "Target Sliver" is any Sliver permanent, so a noncreature one is a legal target too.
 */
val VedalkenAethermage = card("Vedalken Aethermage") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Vedalken Wizard"
    power = 1
    toughness = 2
    oracleText = "Flash (You may cast this spell any time you could cast an instant.)\n" +
        "When this creature enters, return target Sliver to its owner's hand.\n" +
        "Wizardcycling {3} ({3}, Discard this card: Search your library for a Wizard card, reveal it, put it into your hand, then shuffle.)"

    keywords(Keyword.FLASH)
    keywordAbility(KeywordAbility.typecycling("Wizard", "{3}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val sliver = target(TargetFilter(GameObjectFilter.Permanent.withSubtype("Sliver")))
        effect = Effects.ReturnToHand(sliver)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "61"
        artist = "William Simpson"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/496eb37d-5c8f-4dd7-a0a7-3ed1bd2210d6.jpg"
    }
}
