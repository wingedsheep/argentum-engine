package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter

/**
 * Story Circle
 * {1}{W}{W}
 * Enchantment
 * As this enchantment enters, choose a color.
 * {W}: The next time a source of your choice of the chosen color would deal damage to you this
 * turn, prevent that damage.
 *
 * A Circle of Protection whose colour is picked as it enters: `EntersWithChoice(COLOR)` stamps the
 * colour on the permanent, and the `Chosen` shield's `withChosenColor()` eligibility reads it back
 * (the prevention executor falls back to the source's entered-with colour when nothing chose one
 * during resolution).
 */
val StoryCircle = card("Story Circle") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "As this enchantment enters, choose a color.\n" +
        "{W}: The next time a source of your choice of the chosen color would deal damage to you " +
        "this turn, prevent that damage."

    replacementEffect(EntersWithChoice(ChoiceType.COLOR))

    activatedAbility {
        cost = Costs.Mana("{W}")
        effect = Effects.PreventDamage(
            sources = PreventionSourceFilter.Chosen(
                GameObjectFilter.Any.withChosenColor()
            ),
            nextInstanceOnly = true
        )
        description = "{W}: The next time a source of your choice of the chosen color would deal " +
            "damage to you this turn, prevent that damage."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "51"
        artist = "Bradley Williams"
        imageUri = "https://cards.scryfall.io/normal/front/6/7/675378bb-7dc1-4bc8-b026-27e6e8e72e18.jpg?1783945973"
    }
}
