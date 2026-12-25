package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Spaceshift = card("Spaceshift") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Exile target artifact or creature, then return that card to the battlefield under its owner's " +
        "control with a +1/+1 counter on it."

    spell {
        val t = target(TargetFilter(GameObjectFilter.CreatureOrArtifact))
        effect = Effects.Exile(t) then Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.EXILE, addCounterType = CounterType.PLUS_ONE_PLUS_ONE)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "640"
        artist = "Aleksi Briclot"
        flavorText = "\"My quest takes me through strange myriad dimensions. For a lesser being this would be a fatal endeavor, but Thanos endures.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5c618451-5cf5-4cdc-b957-733960e6001e.jpg?1783903067"
    }
}
