package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Reaper of Sheoldred — New Phyrexia #72
 * {4}{B} · Creature — Phyrexian Horror · 2/5
 *
 * "A source" is any source, its own controller's included: `isDealtDamage(by = Any)` triggers once
 * per source, and [EffectTarget.ControllerOfDamageSource] keeps naming that source's controller
 * after the source has left the stack or the battlefield.
 */
val ReaperOfSheoldred = card("Reaper of Sheoldred") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Horror"
    power = 2
    toughness = 5
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n" +
        "Whenever a source deals damage to this creature, that source's controller gets a poison counter."

    keywords(Keyword.INFECT)

    triggeredAbility {
        trigger = Triggers.self.isDealtDamage(by = GameObjectFilter.Any)
        effect = Effects.AddCounters(CounterType.POISON, 1, EffectTarget.ControllerOfDamageSource)
        description = "Whenever a source deals damage to this creature, that source's controller gets a poison counter."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "72"
        artist = "Stephan Martiniere"
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a300a645-aec6-4cda-8c11-1e8a6af056ff.jpg?1783941311"
        ruling(
            "2011-06-01",
            "The source's controller will get one poison counter for each time that source deals damage to " +
                "Reaper of Sheoldred, not one poison counter for each 1 damage dealt."
        )
    }
}
