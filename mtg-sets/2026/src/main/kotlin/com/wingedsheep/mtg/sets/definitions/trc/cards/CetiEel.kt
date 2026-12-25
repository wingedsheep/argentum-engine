package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CetiEel = card("Ceti Eel") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Worm"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, mill two cards, then put a +1/+1 counter on this creature for each " +
        "artifact and/or creature card in your graveyard. (To mill two cards, put the top two cards of " +
        "your library into your graveyard.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Library.mill(2) then Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.zone(Player.You, Zone.GRAVEYARD, GameObjectFilter.CreatureOrArtifact).count(), EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "153"
        artist = "Monztre"
        flavorText = "Ceti Alpha V's only remaining native life-form was a parasite who left hosts susceptible to suggestion."
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8ba16590-26bb-4bc9-9147-b7f4728da549.jpg?1785981107"
    }
}
