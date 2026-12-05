package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Arrogant Bloodlord
 * {1}{B}{B}
 * Creature — Vampire Knight
 * 4/4
 *
 * Whenever this creature blocks or becomes blocked by a creature with power 1 or less, destroy
 * this creature at end of combat.
 *
 * Modeling notes:
 *  - "Blocks or becomes blocked by **a** creature with power 1 or less" is the per-partner wording
 *    (CR 509.3b/509.3d), so `blocksOrBecomesBlocked(by)` keeps its default of one trigger per
 *    matching partner. Two small blockers mean two delayed destroys; the second finds the
 *    Bloodlord already gone and does nothing, so the result is the same.
 *  - "Destroy this creature at end of combat" is a delayed trigger at [Step.END_COMBAT] — the same
 *    shape as Venom, but aimed at the source rather than the combat partner.
 */
val ArrogantBloodlord = card("Arrogant Bloodlord") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Knight"
    power = 4
    toughness = 4
    oracleText = "Whenever this creature blocks or becomes blocked by a creature with power 1 or " +
        "less, destroy this creature at end of combat."

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked(GameObjectFilter.Creature.powerAtMost(1))
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            effect = Effects.Destroy(EffectTarget.Self),
        )
        description = "Whenever this creature blocks or becomes blocked by a creature with power 1 " +
            "or less, destroy this creature at end of combat."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "94"
        artist = "Mike Bierek"
        flavorText = "\"I would rather take my own head than be thwarted by a presumptuous wretch " +
            "with a shield and a dream.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5ed08a7f-6682-46a4-89df-b9b418df3f1a.jpg?1783941989"
    }
}
