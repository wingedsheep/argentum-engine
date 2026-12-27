package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.modular
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ArcboundCrusher = card("Arcbound Crusher") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Juggernaut"
    power = 0
    toughness = 0
    oracleText = "Trample\n" +
        "Whenever another artifact enters, put a +1/+1 counter on this creature.\n" +
        "Modular 1 (This creature enters with a +1/+1 counter on it. When it dies, you may put its +1/+1 " +
        "counters on target artifact creature.)"

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Artifact).enters()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    modular(1)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "95"
        artist = "Michael Sutfin"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/748448bb-a1b2-4e84-b09a-5ecc4322f3c6.jpg?1783944430"
        ruling("2006-09-25", "If this creature gets enough -1/-1 counters put on it to cause its toughness to be 0 or less (or the damage marked on it to be lethal), modular will put a number of +1/+1 counters on the target artifact creature equal to the number of +1/+1 counters on this creature before it left the battlefield.")
    }
}
