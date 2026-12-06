package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.WasKicked
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Tempest Owl
 * {1}{U}
 * Creature — Bird
 * 1/2
 *
 * Kicker {4}{U} (You may pay an additional {4}{U} as you cast this spell.)
 * Flying
 * When this creature enters, if it was kicked, tap up to three target permanents.
 */
val TempestOwl = card("Tempest Owl") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird"
    power = 1
    toughness = 2
    oracleText = "Kicker {4}{U} (You may pay an additional {4}{U} as you cast this spell.)\n" +
        "Flying\n" +
        "When this creature enters, if it was kicked, tap up to three target permanents."

    keywordAbility(KeywordAbility.kicker("{4}{U}"))
    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = WasKicked
        targets(TargetFilter.Permanent, count = 3, optional = true)
        effect = Effects.TapEachTarget()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "72"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d173dda8-de9f-4148-b5be-85d1a4c4faf6.jpg?1783942158"
    }
}
