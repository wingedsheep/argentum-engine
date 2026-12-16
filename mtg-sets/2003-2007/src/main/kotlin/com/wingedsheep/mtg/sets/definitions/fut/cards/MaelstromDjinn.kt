package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Maelstrom Djinn — Future Sight #39
 * {7}{U} · Creature — Djinn · 5/6
 * Flying
 * Morph {2}{U}
 * When this creature is turned face up, put two time counters on it and it gains vanishing.
 *
 * The gained vanishing has no number (CR 702.63b): the trigger supplies the counters, and the
 * engine derives the upkeep countdown and last-counter sacrifice from the projected keyword. Each
 * time it's turned face up it gains another instance, and each counts down separately
 * (CR 702.63c, and the 2007-05-01 ruling).
 */
val MaelstromDjinn = card("Maelstrom Djinn") {
    manaCost = "{7}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Djinn"
    power = 5
    toughness = 6
    oracleText = "Flying\n" +
        "Morph {2}{U} (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time for its morph cost.)\n" +
        "When this creature is turned face up, put two time counters on it and it gains vanishing. " +
        "(At the beginning of your upkeep, remove a time counter from it. When the last is removed, sacrifice it.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.turnedFaceUp()
        effect = Effects.AddCounters(CounterType.TIME, 2, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.VANISHING, EffectTarget.Self, Duration.Permanent)
        description = "When this creature is turned face up, put two time counters on it and it gains vanishing."
    }

    morph = "{2}{U}"

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Hideaki Takamura"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c102f29-6f3f-4f97-8177-4307586bd1b2.jpg?1783943122"
        ruling(
            "2007-05-01",
            "If Maelstrom Djinn turns face up and then is somehow turned face down, it will still have vanishing " +
                "and time counters. The vanishing ability will continue to work as normal. If it's turned face up " +
                "again, it will get more time counters on it, but it will also get another copy of vanishing. Both " +
                "abilities would trigger during its controller's upkeep.",
        )
    }
}
