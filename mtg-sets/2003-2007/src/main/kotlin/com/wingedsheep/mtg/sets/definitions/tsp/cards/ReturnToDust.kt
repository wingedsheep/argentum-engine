package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

/**
 * Return to Dust — Time Spiral #39
 * {2}{W}{W} · Instant · Uncommon
 *
 * Exile target artifact or enchantment. If you cast this spell during your main phase, you may exile
 * up to one other target artifact or enchantment.
 *
 * The second target can be chosen whenever the spell is cast; only its exile depends on the phase.
 * [Conditions.IsYourMainPhase] at resolution equals the cast-time phase, since a phase only ends with
 * an empty stack, and [Conditions.YouCastIt] keeps a copy, which wasn't cast, to the first target.
 * The [GameObjectFilter.Any] test only asks whether there is a still-legal second target, so the
 * "you may" isn't asked about nothing. It doesn't re-read the type, which exiling the first target
 * may just have changed.
 */
val ReturnToDust = card("Return to Dust") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Exile target artifact or enchantment. If you cast this spell during your main phase, " +
        "you may exile up to one other target artifact or enchantment."

    spell {
        val first = target(TargetFilter.ArtifactOrEnchantment)
        val second = target(
            TargetOther(
                TargetObject(filter = TargetFilter.ArtifactOrEnchantment, optional = true),
                excludeSource = false,
            )
        )
        effect = Effects.Exile(first) then Effects.If(
            condition = Conditions.All(
                Conditions.YouCastIt(),
                Conditions.IsYourMainPhase,
                Conditions.TargetMatchesFilter(GameObjectFilter.Any, second),
            ),
            // The subject shows the player which of the two targets the question is about.
            then = Effects.May(Effects.Exile(second)).copy(subject = second),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "39"
        artist = "Wayne Reynolds"
        flavorText = "Some timelines forever fray, branch, and intermingle. Others end abruptly."
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48185c8f-ac41-46e2-85b1-760abac914ac.jpg?1783943250"
        ruling("2021-03-19", "If a spell or ability copies Return to Dust, the copy exiles only the first target artifact or enchantment. This is because the copy wasn't cast at all.")
        ruling("2021-03-19", "Return to Dust can always target a second artifact or enchantment; it just won't exile it if it's not your main phase when you cast Return to Dust.")
    }
}
