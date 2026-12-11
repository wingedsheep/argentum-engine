package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CardNamePool
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Declaration of Naught
 * {U}{U}
 * Enchantment
 * As this enchantment enters, choose a card name.
 * {U}: Counter target spell with the chosen name.
 *
 * Modeling notes:
 * - The as-enters naming is [EntersWithChoice]`(ChoiceType.CARD_NAME, CardNamePool.ANY)`, stored
 *   durably on the permanent under `ChoiceSlot.CARD_NAME`.
 * - The target is a spell filtered by `namedFromChosenComponent()`, which reads that name off the
 *   ability's source; target discovery and resolution-time validation both pass the source.
 *   A spell cast face down has no name, so it is never a legal target.
 */
val DeclarationOfNaught = card("Declaration of Naught") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "As this enchantment enters, choose a card name.\n" +
        "{U}: Counter target spell with the chosen name."

    replacementEffect(
        EntersWithChoice(
            choiceType = ChoiceType.CARD_NAME,
            cardNamePool = CardNamePool.ANY,
        )
    )

    activatedAbility {
        cost = Costs.Mana("{U}")
        target(TargetFilter.SpellOnStack.namedFromChosenComponent())
        effect = Effects.CounterSpell()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Rob Alexander"
        flavorText = "Every story, even a faerie tale, comes to an end."
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e67d62f-9629-463b-a445-4181f6fafd0f.jpg?1783942800"
        ruling("2008-04-01", "You can name either half of a split card, but not both. If a player casts the half with the chosen name, it can be targeted by the second ability. In addition, if a player casts a fused split spell with the chosen name, it can be targeted by the second ability.")
    }
}
