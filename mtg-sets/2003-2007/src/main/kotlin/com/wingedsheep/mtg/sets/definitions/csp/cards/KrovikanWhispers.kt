package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlEnchantedPermanent
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/** "Put into a graveyard from the battlefield" is `Triggers.self.dies()`, as on Rancor. */
val KrovikanWhispers = card("Krovikan Whispers") {
    manaCost = "{3}{U}"
    colorIdentity = "UB"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Cumulative upkeep {U} or {B} (At the beginning of your upkeep, put an age counter on this permanent, then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "You control enchanted creature.\n" +
        "When this Aura is put into a graveyard from the battlefield, you lose 2 life for each age counter on it."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    cumulativeUpkeep(ManaCost.parse("{U/B}"), costText = "{U} or {B}")

    staticAbility { ability = ControlEnchantedPermanent }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.LoseLife(
            DynamicAmounts.lastKnownSourceCounters(CounterType.AGE) * 2,
            EffectTarget.Controller
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "39"
        artist = "Nick Percival"
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9ac2469-db92-44e4-8930-96f2c40c60f1.jpg?1783943359"
    }
}
