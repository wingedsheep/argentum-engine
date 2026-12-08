package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Bloodhall Ooze
 * {R}
 * Creature — Ooze
 * 1/1
 * At the beginning of your upkeep, if you control a black permanent, you may put a +1/+1 counter
 * on this creature.
 * At the beginning of your upkeep, if you control a green permanent, you may put a +1/+1 counter
 * on this creature.
 *
 * Two independent upkeep triggers, each with Conflux's intervening "if" (Kederekt Parasite's
 * [Conditions.YouControl] over a coloured permanent — checked on trigger and again on resolution)
 * and an optional ("you may") counter.
 */
val BloodhallOoze = card("Bloodhall Ooze") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Ooze"
    power = 1
    toughness = 1
    oracleText = "At the beginning of your upkeep, if you control a black permanent, you may put a +1/+1 counter on this creature.\n" +
        "At the beginning of your upkeep, if you control a green permanent, you may put a +1/+1 counter on this creature."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.YouControl(GameObjectFilter.Permanent.withColor(Color.BLACK))
        effect = Effects.May(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.YouControl(GameObjectFilter.Permanent.withColor(Color.GREEN))
        effect = Effects.May(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "59"
        artist = "Jaime Jones"
        flavorText = "A drop of blood spilled from the first dragon."
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e8b7208e-aa64-43fa-b7f8-8d40d7005358.jpg?1783942481"
        ruling(
            "2009-02-01",
            "The \"intervening 'if' clause\" means that (1) the ability won't trigger at all unless you control a permanent of the specified color, and (2) the ability will do nothing unless you control a permanent of the specified color at the time it resolves.",
        )
        ruling(
            "2009-02-01",
            "A permanent that's both black and green will allow both abilities to trigger (as will separate black permanents and green permanents, of course).",
        )
    }
}
