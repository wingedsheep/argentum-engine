package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Awakening = card("Awakening") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each upkeep, untap all creatures and lands."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature or GameObjectFilter.Land),
            Effects.Untap(EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "101"
        artist = "Dan Frazier"
        flavorText = "\"There are times when destiny calls forth a people and demands an action. *Now* is the time. *We* are the people. *This* is our action. Charge!\"\n—Eladamri, Lord of Leaves"
        imageUri = "https://cards.scryfall.io/normal/front/5/9/59612c02-6028-4953-ac4d-aca94b0ce4b9.jpg?1783946552"
        ruling("2006-05-01", "In Two-Headed Giant, triggers only once per upkeep, not once for each player.")
    }
}
