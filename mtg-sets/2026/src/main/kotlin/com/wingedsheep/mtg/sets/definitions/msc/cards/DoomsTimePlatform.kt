package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DoomsTimePlatform = card("Doom's Time Platform") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever you attack, exile target nonland card from your graveyard with two time counters on it. " +
        "If it doesn't have suspend, it gains suspend. (At the beginning of your upkeep, remove a time " +
        "counter. When the last is removed, you may cast it without paying its mana cost. If it's a " +
        "creature, it has haste.)"

    triggeredAbility {
        trigger = Triggers.you.attacks()
        val t = target(TargetFilter(GameObjectFilter.Nonland.ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.Exile(t) then Effects.Suspend(t, timeCounters = 2)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "103"
        artist = "L J Koh"
        flavorText = "\"Time itself yields to Doom.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6f7935d1-d588-40ca-804f-bac56d986d74.jpg?1783903262"
    }
}
