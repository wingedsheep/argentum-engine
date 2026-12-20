package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Sudden Spoiling — Time Spiral #135
 * {1}{B}{B}
 * Instant
 * Split second
 * Until end of turn, creatures target player controls lose all abilities and have base power and
 * toughness 0/2.
 *
 * [Effects.ForEachInGroup] snapshots the target player's creatures as the spell resolves, so
 * creatures they get later in the turn are unaffected.
 */
val SuddenSpoiling = card("Sudden Spoiling") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Split second (As long as this spell is on the stack, players can't cast spells or " +
        "activate abilities that aren't mana abilities.)\n" +
        "Until end of turn, creatures target player controls lose all abilities and have base power " +
        "and toughness 0/2."

    keywords(Keyword.SPLIT_SECOND)

    spell {
        val player = target(Targets.Player)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.targetPlayerControls(player))
        ) { creature ->
            Effects.RemoveAllAbilities(creature) then
                Effects.SetBasePowerAndToughness(0, 2, creature)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "135"
        artist = "Alan Pollack"
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9f89f1e4-4d55-48b8-bf81-54cfd34f4aa0.jpg?1783943227"
        ruling("2021-03-19", "Sudden Spoiling overwrites any effects that set a creature's power and toughness. Any existing effects or counters that raise, lower, or switch a creature's power and/or toughness continue to apply to the creature's newly-set power and toughness.")
        ruling("2021-03-19", "Sudden Spoiling affects only creatures the target player controls at the time it resolves. Creatures they begin to control later in the turn won't change power and toughness or lose abilities.")
        ruling("2021-03-19", "Players still get priority while a card with split second is on the stack; their options are just limited to mana abilities and certain special actions.")
        ruling("2021-03-19", "Players may turn face-down creatures face up while a spell with split second is on the stack.")
        ruling("2021-03-19", "Split second doesn't stop triggered abilities from triggering, such as that of Chalice of the Void. If one does, its controller puts it on the stack and chooses targets for it, if any. Those abilities will resolve as normal.")
    }
}
