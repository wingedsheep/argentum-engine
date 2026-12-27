package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.modular
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ArcboundTracker = card("Arcbound Tracker") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Artifact Creature — Dog"
    power = 0
    toughness = 0
    oracleText = "Menace\n" +
        "Modular 2 (This creature enters with two +1/+1 counters on it. When it dies, you may put its +1/+1 counters on target artifact creature.)\n" +
        "Whenever you cast a spell other than your first spell each turn, put a +1/+1 counter on this creature."

    keywords(Keyword.MENACE)

    modular(2)

    triggeredAbility {
        trigger = Triggers.you.casts()
        interveningIf = Conditions.YouCastSpellsThisTurn(2)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "112"
        artist = "Campbell White"
        imageUri = "https://cards.scryfall.io/normal/front/8/8/881175c4-fee5-4c39-ad25-145ef73569ce.jpg?1783926850"
        ruling("2021-06-18", "Arcbound Tracker will consider spells you cast before it was on the battlefield. For example, if Arcbound Tracker is the first spell you cast in a turn, each subsequent spell you cast after it's on the battlefield will cause the last ability to trigger.")
        ruling("2021-06-18", "If this creature gets enough -1/-1 counters put on it to cause it to go to the graveyard, modular will put a number of +1/+1 counters on the target artifact creature equal to the number of +1/+1 counters on this creature before it left the battlefield.")
    }
}
