package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val AmbitiousDragonborn = card("Ambitious Dragonborn") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dragon Barbarian"
    power = 0
    toughness = 0
    oracleText = "This creature enters with X +1/+1 counters on it, where X is the greatest power among creatures " +
        "you control and creature cards in your graveyard."

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.max(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).maxPower(), DynamicAmounts.zone(Player.You, Zone.GRAVEYARD, GameObjectFilter.Creature).maxPower())))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "213"
        artist = "Gaboleps"
        flavorText = "The raging green dragon left destruction—and at least one admirer—in its wake."
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e56a516-d71a-49c4-a929-9a8973125d3c.jpg?1783922722"
        ruling("2022-06-10", "Ambitious Dragonborn is not yet on the battlefield when its effect looks for the creature or creature card with the greatest power, so any creatures that have a bonus to their power based on the number of creatures on the battlefield won't count it until after it enters with counters.")
    }
}
