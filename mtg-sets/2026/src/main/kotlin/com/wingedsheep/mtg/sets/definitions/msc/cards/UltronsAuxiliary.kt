package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UltronsAuxiliary = card("Ultron's Auxiliary") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Robot Villain"
    power = 1
    toughness = 1
    oracleText = "Menace\n" +
        "Whenever another artifact is put into your graveyard from the battlefield or an artifact card is " +
        "put into your graveyard from anywhere other than the battlefield, put a +1/+1 counter on this " +
        "creature."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Artifact.ownedByYou()).dies()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Artifact.ownedByYou()).changesZone(to = Zone.GRAVEYARD, excludeFrom = Zone.BATTLEFIELD)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "669"
        artist = "Svetlin Velinov"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6f246bc-beb1-4dc6-9603-8f3b8fc65edb.jpg?1783903056"
    }
}
