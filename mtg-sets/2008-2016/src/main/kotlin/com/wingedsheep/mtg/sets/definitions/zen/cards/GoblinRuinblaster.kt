package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.WasKicked
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Goblin Ruinblaster
 * {2}{R}
 * Creature — Goblin Shaman
 * 2/1
 *
 * Kicker {R} (You may pay an additional {R} as you cast this spell.)
 * Haste
 * When this creature enters, if it was kicked, destroy target nonbasic land.
 */
val GoblinRuinblaster = card("Goblin Ruinblaster") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Shaman"
    power = 2
    toughness = 1
    oracleText = "Kicker {R} (You may pay an additional {R} as you cast this spell.)\n" +
        "Haste\n" +
        "When this creature enters, if it was kicked, destroy target nonbasic land."

    keywordAbility(KeywordAbility.kicker("{R}"))
    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = WasKicked
        val t = target(TargetFilter.NonbasicLand)
        effect = Effects.Move(t, Zone.GRAVEYARD, byDestruction = true)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "127"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d95d1f3-7ec1-4279-ade7-3f339f2f33da.jpg?1783942144"
    }
}
