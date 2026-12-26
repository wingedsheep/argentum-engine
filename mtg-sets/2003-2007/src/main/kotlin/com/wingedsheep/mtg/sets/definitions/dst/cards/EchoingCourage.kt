package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val EchoingCourage = card("Echoing Courage") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target creature and all other creatures with the same name as that creature get +2/+2 until end " +
        "of turn."

    spell {
        val t = target(TargetFilter.Creature)
        // A nameless target is affected itself but shares no name.
        val affected = GameObjectFilter.Creature.sharingNameWith(t) or
            GameObjectFilter.Creature.withStatePredicate(StatePredicate.IsEntity(t))
        effect = Patterns.Group.modifyStatsForAll(2, 2, GroupFilter(affected))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "74"
        artist = "Greg Staples"
        flavorText = "A single seed unleashes a flurry of growth."
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6f37bf33-f340-44eb-a092-1cb9385c8981.jpg?1783944436"
        ruling("2022-06-10", "Unless a token is a copy of another permanent or was explicitly given a name by the effect that created it, its name is the subtypes it was given when it was created plus the word \"Token.\" For example, if an effect creates a 1/1 Soldier creature token, that token is named \"Soldier Token.\"")
        ruling("2018-03-16", "Echoing Courage has only one target. Other creatures with that name are not targeted. For example, a creature with protection from green will still get +2/+2 if it has the same name as the target creature.")
        ruling("2018-03-16", "If the target creature is an illegal target by the time Echoing Courage tries to resolve, the spell doesn't resolve. No creatures get +2/+2.")
        ruling("2018-03-16", "A face-down creature has no name, so it can't share a name with anything. This includes other creatures with no name.")
    }
}
