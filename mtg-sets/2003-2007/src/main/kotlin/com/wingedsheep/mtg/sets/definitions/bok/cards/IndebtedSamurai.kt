package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val IndebtedSamurai = card("Indebted Samurai") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Samurai"
    power = 2
    toughness = 3
    oracleText = "Bushido 1 (Whenever this creature blocks or becomes blocked, it gets +1/+1 until end of turn.)\n" +
        "Whenever a Samurai you control dies, you may put a +1/+1 counter on this creature."

    keywordAbility(KeywordAbility.bushido(1))

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Samurai").youControl()).dies()
        effect = Effects.May(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "9"
        artist = "Carl Critchlow"
        flavorText = "\"Forgive me, Saburo. I could not save you. But your blade will not rest in my hand.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bb03bc2b-6d39-4315-964c-ca7db2db054a.jpg?1783944214"
    }
}
