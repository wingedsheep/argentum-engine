package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Fulgent Distraction — Scars of Mirrodin #7 (canonical printing, only printing)
 * {2}{W} · Instant
 *
 * Choose two target creatures. Tap those creatures, then unattach all Equipment from them.
 *
 * Exactly two targets (not "up to"), so the spell can't be cast with fewer than two creatures on
 * the battlefield. The tap pass ([Effects.TapEachTarget], Blinding Beam's shape) runs over both
 * creatures first; then a second per-target pass gathers the Equipment attached to each one and
 * unattaches it (Disarm's shape, run per target as Silence the Believers does with Auras). Both
 * passes visit only still-legal targets, so an illegal creature is neither tapped nor stripped.
 */
val FulgentDistraction = card("Fulgent Distraction") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Choose two target creatures. Tap those creatures, then unattach all Equipment from them."

    spell {
        targets(TargetFilter.Creature, count = 2)
        effect = Effects.TapEachTarget() then Effects.ForEachTarget(
            Effects.Pipeline {
                val equipment = gather(
                    CardSource.AttachedTo(
                        host = EffectTarget.ContextTarget(0),
                        filter = GameObjectFilter.Artifact.withSubtype(Subtype.EQUIPMENT),
                    )
                )
                run(Effects.ForEachInCollection(equipment, Effects.UnattachEquipment(EffectTarget.IterationEntity)))
            }
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "7"
        artist = "Nic Klein"
        flavorText = "\"Channeling the white-hot power of all five suns creates a pretty good diversion.\"\n—Yavash of the Accorders"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c33a8cf1-e413-4633-b348-2ef594a945a5.jpg?1783941745"
        ruling(
            "2011-01-01",
            "You must target two creatures as you cast Fulgent Distraction. If you can't (because there's just " +
                "one creature on the battlefield, perhaps), you can't cast the spell."
        )
        ruling("2011-01-01", "Fulgent Distraction can target tapped and/or unequipped creatures.")
        ruling(
            "2011-01-01",
            "If one of the targeted creatures is an illegal target by the time Fulgent Distraction resolves, that " +
                "creature won't become tapped and no Equipment will be unattached from it. The other creature will " +
                "still be affected. If both of the targeted creatures are illegal targets by the time Fulgent " +
                "Distraction resolves, the spell doesn't resolve."
        )
    }
}
