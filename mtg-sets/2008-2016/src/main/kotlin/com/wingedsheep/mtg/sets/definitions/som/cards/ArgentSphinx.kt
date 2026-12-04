package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Argent Sphinx — Scars of Mirrodin #28
 * {2}{U}{U} · Creature — Sphinx · 4/3
 *
 * Flying
 * Metalcraft — {U}: Exile this creature. Return it to the battlefield under your control at the
 * beginning of the next end step. Activate only if you control three or more artifacts.
 *
 * Metalcraft gates activation only ([ActivationRestriction.OnlyIfCondition], as Mox Opal): the
 * delayed return fires whatever you control by then. The blink is the Stenn shape, with the return
 * under the ability controller's control ([EffectTarget.Controller]) — so a stolen Sphinx comes back
 * to whoever activated it, per the ruling.
 */
val ArgentSphinx = card("Argent Sphinx") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Sphinx"
    power = 4
    toughness = 3
    oracleText = "Flying\n" +
        "Metalcraft — {U}: Exile this creature. Return it to the battlefield under your control at the " +
        "beginning of the next end step. Activate only if you control three or more artifacts."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{U}")
        effect = Effects.Move(EffectTarget.Self, Zone.EXILE) then
            Effects.CreateDelayedTrigger(
                step = Step.END,
                effect = Effects.Move(
                    target = EffectTarget.Self,
                    destination = Zone.BATTLEFIELD,
                    controllerOverride = EffectTarget.Controller
                )
            )
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(
                Conditions.YouControlAtLeast(3, GameObjectFilter.Artifact)
            )
        )
        description = "Exile this creature. Return it to the battlefield under your control at the " +
            "beginning of the next end step."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Chris Rahn"
        flavorText = "A great mirage, a dream of wings and silver."
        imageUri = "https://cards.scryfall.io/normal/front/2/8/280e75af-7e43-4c15-a8a8-bec7389c6c4e.jpg?1783941740"
        ruling("2011-01-01", "If you activate Argent Sphinx's metalcraft ability, Argent Sphinx will return to the battlefield at the beginning of the next end step no matter how many artifacts you control at that time.")
        ruling("2011-01-01", "If you activate Argent Sphinx's metalcraft ability during a turn's end step, Argent Sphinx will return to the battlefield at the beginning of the following turn's end step.")
        ruling("2011-01-01", "If you control an Argent Sphinx owned by another player and activate its ability, Argent Sphinx will return to the battlefield under your control at the beginning of the next end step. You'll retain control of it indefinitely.")
    }
}
