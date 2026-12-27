package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantWard
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MyChampionStandsSupreme = card("My Champion Stands Supreme") {
    colorIdentity = ""
    typeLine = "Ongoing Scheme"
    oracleText = "(An ongoing scheme remains face up until it's abandoned.)\nYour commander has ward {2}.\nWhenever your commander attacks, put two +1/+1 counters on it.\nWhen your commander leaves the battlefield, abandon this scheme."

    val commander = GameObjectFilter.Permanent.commander().ownedByYou()

    staticAbility {
        ability = GrantWard(WardCost.Mana("{2}"), GroupFilter(commander))
    }

    triggeredAbility {
        trigger = Triggers.a(commander).attacks()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.TriggeringEntity)
    }

    triggeredAbility {
        trigger = Triggers.a(commander).leaves()
        effect = VariantEffects.abandonScheme()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "341"
        artist = "Justyna Dura"
        imageUri = "https://cards.scryfall.io/normal/front/0/3/034530f2-0a63-4b9e-a043-948507b45faa.jpg?1783909540"
    }
}
