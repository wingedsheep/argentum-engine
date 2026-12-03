package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Magnetic Mine
 * {4}
 * Artifact
 * Whenever another artifact is put into a graveyard from the battlefield, this artifact deals
 * 2 damage to that artifact's controller.
 *
 * Any other artifact, any controller. "That artifact's controller" is read off the dead
 * artifact's last-known information — [EffectTarget.ControllerOfTriggeringEntity] falls back to
 * the last-known controller once the triggering permanent has left the battlefield, so a stolen
 * artifact hurts the player who controlled it, not its owner.
 */
val MagneticMine = card("Magnetic Mine") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever another artifact is put into a graveyard from the battlefield, this " +
        "artifact deals 2 damage to that artifact's controller."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Artifact).dies()
        effect = Effects.DealDamage(2, EffectTarget.ControllerOfTriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "113"
        artist = "David Rapoza"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5ed2f7dc-3ada-4490-8c1f-1d03bd4840f5.jpg?1783941368"
        ruling(
            "2011-06-01",
            "Magnetic Mine will not trigger when it is put into a graveyard from the battlefield " +
                "itself, although it will trigger if another artifact is put into the graveyard " +
                "from the battlefield at the same time."
        )
    }
}
