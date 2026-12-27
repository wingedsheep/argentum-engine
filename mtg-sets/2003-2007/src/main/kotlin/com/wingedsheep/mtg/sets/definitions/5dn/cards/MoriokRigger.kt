package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MoriokRigger = card("Moriok Rigger") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Rogue Rigger"
    power = 2
    toughness = 2
    oracleText = "Whenever an artifact is put into a graveyard from the battlefield, you may put a +1/+1 counter on " +
        "this creature."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Artifact).dies()
        optional = true
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "54"
        artist = "Wayne England"
        flavorText = "The Moriok scavenge for weapons, for armor, for food—and ultimately for their souls."
        imageUri = "https://cards.scryfall.io/normal/front/4/7/47ffdeb8-52d2-4059-b9c6-0ad71b96516a.jpg?1783944398"
    }
}
