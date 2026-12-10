package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Dusk Urchins
 * {2}{B}
 * Creature — Ouphe
 * 4/3
 * Whenever this creature attacks or blocks, put a -1/-1 counter on it.
 * When this creature dies, draw a card for each -1/-1 counter on it.
 *
 * Unlike Wicker Warcrawler, the counter lands when the attack/block trigger resolves, before combat
 * damage. The dies trigger resolves with the Urchins already in the graveyard, so the draw count is
 * its last-known -1/-1 counter count, including any counters that killed it.
 */
val DuskUrchins = card("Dusk Urchins") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Ouphe"
    power = 4
    toughness = 3
    oracleText = "Whenever this creature attacks or blocks, put a -1/-1 counter on it.\n" +
        "When this creature dies, draw a card for each -1/-1 counter on it."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.blocks()
        effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.DrawCards(DynamicAmounts.lastKnownSourceCounters(CounterType.MINUS_ONE_MINUS_ONE))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "65"
        artist = "Darrell Riche"
        flavorText = "They spawn from shadow, wreaking chaos until shadow claims them again."
        imageUri = "https://cards.scryfall.io/normal/front/a/d/adce41c5-3a43-4fe0-b84e-8baaad1a0777.jpg"
        ruling("2008-05-01", "If Dusk Urchins has just 1 toughness when it blocks, it will get a -1/-1 counter and be put into the graveyard. The creature that it blocked remains blocked, however.")
        ruling("2008-05-01", "The -1/-1 counter is put on Dusk Urchins during the declare attackers or declare blockers step, whichever is appropriate, so it will be smaller by the time combat damage is dealt.")
    }
}
