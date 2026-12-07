package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Kathari Remnant
 * {2}{U}{B}
 * Creature — Bird Skeleton
 * 0/1
 * Flying
 * {B}: Regenerate this creature.
 * Cascade
 *
 * [Keyword.CASCADE] is display-only; the cascade itself is the `Triggers.self.isCast()` trigger
 * feeding [Effects.Cascade] — the same shape as `arb/cards/BituminousBlast.kt`.
 */
val KathariRemnant = card("Kathari Remnant") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "BU"
    typeLine = "Creature — Bird Skeleton"
    power = 0
    toughness = 1
    oracleText = "Flying\n" +
        "{B}: Regenerate this creature.\n" +
        "Cascade (When you cast this spell, exile cards from the top of your library until you exile a " +
        "nonland card that costs less. You may cast it without paying its mana cost. Put the exiled cards " +
        "on the bottom in a random order.)"

    keywords(Keyword.FLYING, Keyword.CASCADE)

    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    // Cascade — the cast trigger the keyword abbreviates.
    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.Cascade
        description = "Cascade"
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "23"
        artist = "Anthony S. Waters"
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e27c56c6-fd72-4917-96d1-d7f9f8236fa2.jpg"
    }
}
