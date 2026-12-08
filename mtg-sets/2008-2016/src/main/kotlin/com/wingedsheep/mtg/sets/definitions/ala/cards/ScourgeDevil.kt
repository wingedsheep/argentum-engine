package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Scourge Devil
 * {4}{R}
 * Creature — Devil
 * 3/3
 * When this creature enters, creatures you control get +1/+0 until end of turn.
 * Unearth {2}{R}
 */
val ScourgeDevil = card("Scourge Devil") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Devil"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, creatures you control get +1/+0 until end of turn.\n" +
        "Unearth {2}{R} ({2}{R}: Return this card from your graveyard to the battlefield. It gains haste. " +
        "Exile it at the beginning of the next end step or if it would leave the battlefield. " +
        "Unearth only as a sorcery.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Group.modifyStatsForAll(1, 0, GroupFilter.AllCreaturesYouControl)
    }

    unearth("{2}{R}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "113"
        artist = "Dave Kendall"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/976e2ba9-8d23-4aca-8b50-4beb598d4a60.jpg?1783942559"
        ruling("2017-03-14", "Scourge Devil's triggered ability affects only creatures you control at the time it resolves, including Scourge Devil itself. Creatures you begin to control later in the turn won't get +1/+0.")
    }
}
