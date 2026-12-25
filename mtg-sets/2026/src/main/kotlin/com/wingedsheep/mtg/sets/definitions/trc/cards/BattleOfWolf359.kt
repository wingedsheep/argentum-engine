package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val BattleOfWolf359 = card("Battle of Wolf 359") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "All nonartifact creatures get -X/-X until end of turn, where X is the number of artifact " +
        "creatures you control."

    spell {
        effect = Patterns.Group.modifyStatsForAll(-DynamicAmounts.battlefield(Player.You, GameObjectFilter.ArtifactCreature).count(), -DynamicAmounts.battlefield(Player.You, GameObjectFilter.ArtifactCreature).count(), GroupFilter(GameObjectFilter.Creature.nonartifact()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "57"
        artist = "Henry Peters"
        flavorText = "With Picard's tactical knowledge guiding the Collective, the battle lasted only minutes. In the end, the Federation lost thirty-nine ships and eleven thousand souls."
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ffbf8948-e427-466d-8216-18025fb2bb6a.jpg?1794299962"
        ruling("2026-10-07", "The value of X is calculated only once, as Battle of Wolf 359 resolves.")
    }
}
