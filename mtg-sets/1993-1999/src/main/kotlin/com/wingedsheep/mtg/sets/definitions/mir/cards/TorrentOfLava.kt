package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TorrentOfLava = card("Torrent of Lava") {
    manaCost = "{X}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Torrent of Lava deals X damage to each creature without flying.\n" +
        "As long as Torrent of Lava is on the stack, each creature has \"{T}: Prevent the next 1 damage " +
        "that would be dealt to this creature by Torrent of Lava this turn.\""

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreatures.withoutKeyword(Keyword.FLYING),
            Effects.DealDamage(DynamicAmounts.xValue(), EffectTarget.IterationEntity)
        )
    }

    staticAbility {
        activeZones = setOf(Zone.STACK)
        ability = GrantActivatedAbility(
            filter = GroupFilter.AllCreatures,
            ability = ActivatedAbility(
                cost = Costs.Tap,
                effect = Effects.PreventDamage(
                    target = EffectTarget.Self,
                    sources = PreventionSourceFilter.Specific(EffectTarget.GrantingSource),
                    amount = DynamicAmounts.fixed(1),
                    nextInstanceOnly = true
                )
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "199"
        artist = "Kathryn Rathke"
        flavorText = "The mountain's voice shouts us all down."
        imageUri = "https://cards.scryfall.io/normal/front/1/9/19528a24-4968-4742-a2d1-06f94e60f290.jpg?1783947070"
        ruling("2008-08-01", "It grants the activated ability to creatures while on the stack. This allows the ability to be activated and resolved before the Torrent itself resolves.")
        ruling("2004-10-04", "If X is zero, it deals no damage (not -1 damage) to non-flying creatures it taps.")
    }
}
