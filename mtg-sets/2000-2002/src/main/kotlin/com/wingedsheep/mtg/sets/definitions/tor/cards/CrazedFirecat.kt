package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Crazed Firecat — Torment #94
 * {5}{R}{R} · Creature — Elemental Cat · 4/4
 *
 * When this creature enters, flip a coin until you lose a flip. Put a +1/+1 counter on this creature
 * for each flip you won.
 *
 * The flipping can't be stopped early, and all the counters are put on together after the last flip.
 */
val CrazedFirecat = card("Crazed Firecat") {
    manaCost = "{5}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Cat"
    power = 4
    toughness = 4
    oracleText = "When this creature enters, flip a coin until you lose a flip. Put a +1/+1 counter on this " +
        "creature for each flip you won."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.FlipCoinsUntilLoss(storeWinsAs = "firecatWins", mayStop = false) then
            Effects.AddDynamicCounters(
                CounterType.PLUS_ONE_PLUS_ONE,
                DynamicAmounts.storedNumber("firecatWins"),
                EffectTarget.Self,
            )
        description = "When this creature enters, flip a coin until you lose a flip. Put a +1/+1 counter on " +
            "this creature for each flip you won."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "94"
        artist = "Ron Spears"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5ef809de-ff64-4832-95dd-2ebda5942df8.jpg?1783945149"
    }
}
