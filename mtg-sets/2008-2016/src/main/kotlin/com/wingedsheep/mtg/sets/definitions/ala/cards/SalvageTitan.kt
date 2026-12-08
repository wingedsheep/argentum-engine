package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Salvage Titan {4}{B}{B}
 * Artifact Creature — Golem 6/4 (Shards of Alara #84)
 *
 * You may sacrifice three artifacts rather than pay this spell's mana cost.
 * Exile three artifact cards from your graveyard: Return this card from your graveyard to your hand.
 *
 * The alternative cost is the Fireblast shape: a [SelfAlternativeCost] of {0} plus a sacrifice of
 * three artifacts (the Titan itself is on the stack, so it can never be one of them).
 *
 * The graveyard ability's exile cost deliberately does **not** exclude the Titan: per the ruling it
 * is one of the artifact cards that may be exiled to pay. Exiled that way, the return finds it no
 * longer in the graveyard, and `ReturnToHandFromGraveyard`'s from-zone guard leaves it in exile.
 */
val SalvageTitan = card("Salvage Titan") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Golem"
    power = 6
    toughness = 4
    oracleText = "You may sacrifice three artifacts rather than pay this spell's mana cost.\n" +
        "Exile three artifact cards from your graveyard: Return this card from your graveyard to your hand."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.SacrificePermanent(GameObjectFilter.Artifact, count = 3)
        )
    )

    activatedAbility {
        cost = Costs.ExileFromGraveyard(3, GameObjectFilter.Artifact)
        effect = Effects.ReturnToHandFromGraveyard(EffectTarget.Self)
        activateFromZone = Zone.GRAVEYARD
        description = "Exile three artifact cards from your graveyard: Return this card from your graveyard to your hand."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "84"
        artist = "Anthony Francisco"
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2b02c538-c2f9-47ef-9a07-8a41fe172d10.jpg?1783942565"
        ruling(
            "2020-08-07",
            "You may activate its second ability only if Salvage Titan is in your graveyard. To pay this " +
                "ability's cost, you may exile any three artifact cards from your graveyard—including Salvage " +
                "Titan itself. If you exile it to pay the cost, however, it won't be returned to your hand " +
                "when the ability resolves."
        )
    }
}
