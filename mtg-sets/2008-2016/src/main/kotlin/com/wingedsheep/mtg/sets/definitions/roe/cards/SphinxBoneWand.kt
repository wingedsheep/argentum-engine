package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sphinx-Bone Wand
 * {7}
 * Artifact
 * Whenever you cast an instant or sorcery spell, you may put a charge counter on this artifact.
 * If you do, this artifact deals damage equal to the number of charge counters on it to any target.
 *
 * The target is chosen as the trigger goes on the stack; "if you do" is an [Effects.IfYouDo] gated
 * on [SuccessCriterion.CountersAdded], so a Wand that left the battlefield before resolution gets no
 * counter and deals no damage (2010-06-15 ruling). The damage counts the counter just added.
 */
val SphinxBoneWand = card("Sphinx-Bone Wand") {
    manaCost = "{7}"
    typeLine = "Artifact"
    oracleText = "Whenever you cast an instant or sorcery spell, you may put a charge counter on this artifact. " +
        "If you do, this artifact deals damage equal to the number of charge counters on it to any target."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery)
        val anyTarget = target(Targets.Any)
        effect = Effects.May(
            Effects.IfYouDo(
                Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self),
                Effects.DealDamage(DynamicAmounts.countersOnSelf(CounterType.CHARGE), anyTarget),
                successCriterion = SuccessCriterion.CountersAdded
            ),
            prompt = "Put a charge counter on Sphinx-Bone Wand? If you do, it deals damage equal to " +
                "the number of charge counters on it to the target."
        )
        description = "Whenever you cast an instant or sorcery spell, you may put a charge counter on this " +
            "artifact. If you do, this artifact deals damage equal to the number of charge counters on it " +
            "to any target."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "225"
        artist = "Franz Vohwinkel"
        flavorText = "Its host's final curse lies captured within."
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b7da189e-f692-4b91-a452-3c628c3c2b1c.jpg?1783941954"
        ruling(
            "2010-06-15",
            "If the targeted permanent or player is an illegal target by the time the ability resolves, the " +
                "ability doesn't resolve. You won't put a charge counter on Sphinx-Bone Wand and it won't deal damage."
        )
        ruling(
            "2010-06-15",
            "If Sphinx-Bone Wand leaves the battlefield before its ability resolves, you won't be able to put a " +
                "charge counter on it. As a result, it won't deal damage."
        )
    }
}
