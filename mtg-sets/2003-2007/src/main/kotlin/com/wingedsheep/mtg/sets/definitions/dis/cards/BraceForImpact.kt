package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BraceForImpact = card("Brace for Impact") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Prevent all damage that would be dealt to target multicolored creature this turn. For each 1 damage prevented this way, put a +1/+1 counter on that creature."

    spell {
        val t = target(TargetFilter(GameObjectFilter.Creature and GameObjectFilter.Multicolored))
        effect = Effects.PreventDamage(
            target = t,
            onPrevented = Effects.AddDynamicCounters(
                CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.preventedDamage(), EffectTarget.TriggeringEntity
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "5"
        artist = "Dan Murayama Scott"
        flavorText = "Flesh can be tempered by spellcraft and forged ever stronger by the hammers of foes."
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d1f1c57-693f-452b-951f-8c8c23f2ee99.jpg?1783943449"
    }
}
