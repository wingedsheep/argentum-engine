package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Inkfathom Witch
 * {1}{U/B}
 * Creature — Merfolk Wizard
 * 1/1
 * Fear
 * {2}{U}{B}: Each unblocked creature has base power and toughness 4/1 until end of turn.
 *
 * "Each unblocked creature" is every attacking creature with unblocked status, on either side,
 * snapshotted at resolution ([Effects.ForEachInGroup]); before blockers are declared or after combat
 * the group is empty. The set is a layer-7b base P/T effect per creature, so it lasts the turn even
 * after the creatures stop being unblocked as combat ends, and only overrides set-P/T effects that
 * existed before it (rulings 2008-05-01, 2009-10-01).
 */
val InkfathomWitch = card("Inkfathom Witch") {
    manaCost = "{1}{U/B}"
    typeLine = "Creature — Merfolk Wizard"
    power = 1
    toughness = 1
    oracleText = "Fear (This creature can't be blocked except by artifact creatures and/or black creatures.)\n" +
        "{2}{U}{B}: Each unblocked creature has base power and toughness 4/1 until end of turn."

    keywords(Keyword.FEAR)

    activatedAbility {
        cost = Costs.Mana("{2}{U}{B}")
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.unblocked()),
            Effects.SetBasePowerAndToughness(4, 1, EffectTarget.IterationEntity, Duration.EndOfTurn)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "168"
        artist = "Larry MacDougall"
        flavorText = "The murk of the Wanderbrine concealed unseemly rituals designed to bring out the worst in merrowkind."
        imageUri = "https://cards.scryfall.io/normal/front/2/a/2a48062c-faac-4183-830f-919ab255b907.jpg?1783942731"
        ruling("2008-05-01", "An \"unblocked creature\" is a creature that attacked and wasn't blocked. Creatures aren't \"blocked\" or \"unblocked\" until the declare blockers step, so activating this ability before then (or after combat ends) will have no effect.")
        ruling("2008-05-01", "Creatures stop being unblocked as the combat phase ends. However, they'll stay 4/1 until turn ends.")
    }
}
