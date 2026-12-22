package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.madness
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Gorgon Recluse — Time Spiral #111
 * {3}{B}{B} · Creature — Gorgon · 2/4 · Common
 *
 * Whenever this creature blocks or becomes blocked by a nonblack creature, destroy that creature
 * at end of combat.
 * Madness {B}{B}
 *
 * Thicket Basilisk's shape: the filtered `blocksOrBecomesBlocked` trigger fires once per nonblack
 * combat partner, with that partner as `TriggeringEntity`. "Nonblack" is read only as blocks
 * happen; the delayed trigger then destroys that creature whatever its color has become and
 * whether or not the Recluse is still around.
 */
val GorgonRecluse = card("Gorgon Recluse") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Gorgon"
    power = 2
    toughness = 4
    oracleText = "Whenever this creature blocks or becomes blocked by a nonblack creature, destroy that creature at end of combat.\n" +
        "Madness {B}{B} (If you discard this card, discard it into exile. When you do, cast it for its madness cost or put it into your graveyard.)"

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked(GameObjectFilter.Creature.notColor(Color.BLACK))
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            effect = Effects.Destroy(EffectTarget.TriggeringEntity),
        )
        description = "Whenever this creature blocks or becomes blocked by a nonblack creature, " +
            "destroy that creature at end of combat."
    }

    madness("{B}{B}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "111"
        artist = "Darrell Riche"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/abdeb7c9-98bd-4143-87e4-1c78c0ce627e.jpg?1783943233"
        ruling("2021-03-19", "Gorgon Recluse's ability triggers when it blocks or becomes blocked by a nonblack creature and creates a delayed triggered ability that will destroy that creature at the end of combat step. It destroys that creature then even if Gorgon Recluse doesn't survive that long or the creature somehow becomes black.")
    }
}
