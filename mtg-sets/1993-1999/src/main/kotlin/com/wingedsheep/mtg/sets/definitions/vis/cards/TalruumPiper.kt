package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.BlockerQuota
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MustBeBlocked

val TalruumPiper = card("Talruum Piper") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Minotaur"
    power = 3
    toughness = 3
    oracleText = "All creatures with flying able to block this creature do so."

    staticAbility {
        ability = MustBeBlocked(
            quota = BlockerQuota.EVERY,
            blockers = GameObjectFilter.Creature.withKeyword(Keyword.FLYING)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "98"
        artist = "Pete Venters"
        flavorText = "When the Talruum began to play, the dragons fell from the sky to squash the obnoxious noise."
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca2cb9a7-5063-4b31-9782-8bfd784bca0a.jpg?1783946985"
    }
}
