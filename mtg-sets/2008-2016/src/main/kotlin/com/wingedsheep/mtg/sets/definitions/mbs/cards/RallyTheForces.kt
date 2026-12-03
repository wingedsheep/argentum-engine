package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Rally the Forces
 * {2}{R}
 * Instant
 * Attacking creatures get +1/+0 and gain first strike until end of turn.
 *
 * Stampede's shape: one pass over the attackers carrying both the pump and the keyword grant.
 * The group is locked in on resolution — a creature that starts attacking later isn't affected.
 */
val RallyTheForces = card("Rally the Forces") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Attacking creatures get +1/+0 and gain first strike until end of turn."

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.attacking()),
            Effects.ModifyStats(1, 0, EffectTarget.IterationEntity) then
                Effects.GrantKeyword(Keyword.FIRST_STRIKE, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "73"
        artist = "Steven Belledin"
        flavorText = "\"Drive them back! Make their underworld into their grave!\"\n—Koth of the Hammer"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8f251c71-0e83-424d-9e0e-85790289087c.jpg"
    }
}
