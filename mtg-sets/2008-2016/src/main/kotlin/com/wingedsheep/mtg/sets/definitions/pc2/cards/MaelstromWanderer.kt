package com.wingedsheep.mtg.sets.definitions.pc2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter


/**
 * Maelstrom Wanderer
 * {5}{G}{U}{R}
 * Legendary Creature — Elemental
 * 7/5
 * Creatures you control have haste.
 * Cascade, cascade (When you cast this spell, exile cards from the top of your library until you exile a nonland card that costs less. You may cast it without paying its mana cost. Put the exiled cards on the bottom in a random order. Then do it again.)
 */
val MaelstromWanderer = card("Maelstrom Wanderer") {
    manaCost = "{5}{G}{U}{R}"
    colorIdentity = "URG"
    typeLine = "Legendary Creature — Elemental"
    oracleText = "Creatures you control have haste.\nCascade, cascade (When you cast this spell, exile cards from the top of your library until you exile a nonland card that costs less. You may cast it without paying its mana cost. Put the exiled cards on the bottom in a random order. Then do it again.)"
    power = 7
    toughness = 5
    keywords(Keyword.CASCADE)

    // Each instance of cascade triggers separately (CR 702.85c).
    repeat(2) {
        triggeredAbility {
            trigger = Triggers.self.isCast()
            effect = Effects.Cascade
            description = "Cascade"
        }
    }
    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, GroupFilter(GameObjectFilter.Creature.youControl()))
    }
    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "101"
        artist = "Thomas M. Baxa"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/9129baf5-ffa9-4ffb-bcab-19d6a42dbfcc.jpg"
    }
}
