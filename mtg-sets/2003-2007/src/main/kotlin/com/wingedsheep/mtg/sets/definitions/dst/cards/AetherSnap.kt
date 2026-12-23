package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AetherSnap = card("Aether Snap") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Remove all counters from all permanents and exile all tokens."

    spell {
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Permanent), Effects.RemoveAllCounters(EffectTarget.IterationEntity)) then
            Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Permanent.token()), Effects.Move(EffectTarget.IterationEntity, Zone.EXILE))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Kev Walker"
        flavorText = "\"May you wake to find you were only ever a dream.\"\n—Mephidross curse"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d9422b79-2bc5-4d0a-8f91-157d9fc09641.jpg?1783944446"
        ruling("2004-12-01", "Aether Snap removes all counters from permanents, no matter what kind they are.")
        ruling("2004-12-01", "Counters on objects that aren't permanents, such as time counters on a suspended card or poison counters on a player, are unaffected by Aether Snap.")
    }
}
