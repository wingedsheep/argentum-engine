package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Strangling Soot
 * {2}{B}
 * Instant
 * Destroy target creature with toughness 3 or less.
 * Flashback {5}{R}
 */
val StranglingSoot = card("Strangling Soot") {
    manaCost = "{2}{B}"
    colorIdentity = "BR"
    typeLine = "Instant"
    oracleText = "Destroy target creature with toughness 3 or less.\n" +
        "Flashback {5}{R} (You may cast this card from your graveyard for its flashback cost. Then exile it.)"

    spell {
        val creature = target(TargetFilter(GameObjectFilter.Creature.toughnessAtMost(3)))
        effect = Effects.Destroy(creature)
    }

    keywordAbility(KeywordAbility.flashback("{5}{R}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "132"
        artist = "Jim Murray"
        flavorText = "\"What good is your blade without your breath?\"\n—Greht, Gathan warlord"
        imageUri = "https://cards.scryfall.io/normal/front/6/7/6723e552-baf5-4b6a-8af6-843fd8597f6c.jpg"
    }
}
