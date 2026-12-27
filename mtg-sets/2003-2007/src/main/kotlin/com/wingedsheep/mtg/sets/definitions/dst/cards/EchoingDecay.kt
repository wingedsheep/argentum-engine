package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val EchoingDecay = card("Echoing Decay") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Target creature and all other creatures with the same name as that creature get -2/-2 until end " +
        "of turn."

    spell {
        val t = target(TargetFilter.Creature)
        // A nameless target is affected itself but shares no name.
        val affected = GameObjectFilter.Creature.sharingNameWith(t) or
            GameObjectFilter.Creature.withStatePredicate(StatePredicate.IsEntity(t))
        effect = Patterns.Group.modifyStatsForAll(-2, -2, GroupFilter(affected))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "41"
        artist = "Greg Staples"
        flavorText = "A single fear unleashes a torrent of nightmares."
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f8e688e7-8350-4b78-bd49-a6ffdedad556.jpg?1783944444"
    }
}
