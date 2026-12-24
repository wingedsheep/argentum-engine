package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JuniperOrderRanger = card("Juniper Order Ranger") {
    manaCost = "{3}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Creature — Human Knight Ranger"
    power = 2
    toughness = 4
    oracleText = "Whenever another creature you control enters, put a +1/+1 counter on that creature and a +1/+1 " +
        "counter on this creature."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl()).enters()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.TriggeringEntity) then
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "130"
        artist = "Greg Hildebrandt"
        flavorText = "To protect the alliance between Kjeldor and Yavimaya, they trained in the ways of both."
        imageUri = "https://cards.scryfall.io/normal/front/c/e/ce582ff6-6a21-418d-b72c-4402a43be7dc.jpg?1783943323"
        ruling("2006-07-15", "The creature doesn't enter with a +1/+1 counter on it. It enters, then the ability triggers. If either that creature or Juniper Order Ranger leaves the battlefield before the ability resolves, the remaining creature will still get a +1/+1 counter.")
    }
}
