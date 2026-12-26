package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CounterTargetSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CephalidShrine = card("Cephalid Shrine") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever a player casts a spell, counter that spell unless that player pays {X}, where X is the " +
        "number of cards in all graveyards with the same name as the spell."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts()
        val count = DynamicAmounts.count(
            Player.Each, Zone.GRAVEYARD, GameObjectFilter.Any.sharingNameWith(EffectTarget.TriggeringEntity)
        )
        effect = Effects.CounterUnlessDynamicPays(count, targetSource = CounterTargetSource.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "75"
        artist = "Wayne England"
        imageUri = "https://cards.scryfall.io/normal/front/1/3/137e0ac1-3bf2-4583-b44f-c9fe8d7e8882.jpg?1783945264"
    }
}
