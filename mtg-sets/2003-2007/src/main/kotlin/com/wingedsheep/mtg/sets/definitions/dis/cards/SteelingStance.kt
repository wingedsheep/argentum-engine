package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.forecast
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SteelingStance = card("Steeling Stance") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Creatures you control get +1/+1 until end of turn.\n" +
        "Forecast — {W}, Reveal this card from your hand: Target creature gets +1/+1 until end of turn. " +
        "(Activate only during your upkeep and only once each turn.)"

    spell {
        effect = Patterns.Group.modifyStatsForAll(1, 1, GroupFilter.AllCreaturesYouControl)
    }

    forecast("{W}") {
        effect = Effects.ModifyStats(1, 1, target(TargetFilter.Creature))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "18"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f89bd01-310e-4ec2-8d42-052c66ff8d0f.jpg?1783943444"
    }
}
