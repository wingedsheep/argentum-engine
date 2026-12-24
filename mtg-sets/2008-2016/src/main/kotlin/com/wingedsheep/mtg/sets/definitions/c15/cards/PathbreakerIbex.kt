package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val PathbreakerIbex = card("Pathbreaker Ibex") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Goat"
    power = 3
    toughness = 3
    oracleText = "Whenever this creature attacks, creatures you control gain trample and get +X/+X until end of " +
        "turn, where X is the greatest power among creatures you control."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val power = DynamicAmounts.storedNumber("greatestPower")
        effect = Effects.StoreNumber(
            "greatestPower",
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).maxPower(),
        ) then Patterns.Group.pumpAndGrantToAll(power, power, Keyword.TRAMPLE, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Christopher Moeller"
        flavorText = "\"My skills are wasted here.\"\n—Juruk, Kalonian tracker"
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e8072a06-0652-4a38-89b0-fbe1b29d6a8f.jpg?1783938108"
        ruling("2017-07-14", "If this creature's power is negative as its ability resolves, X is considered to be 0.")
        ruling("2025-02-07", "If the greatest power among creatures you control is negative as this creature’s ability resolves, X is considered to be 0.")
    }
}
