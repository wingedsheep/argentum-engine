package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter

val BoneMask = card("Bone Mask") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}: The next time a source of your choice would deal damage to you this turn, prevent that " +
        "damage. Exile cards from the top of your library equal to the damage prevented this way."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.PreventDamage(
            sources = PreventionSourceFilter.Chosen(),
            nextInstanceOnly = true,
            onPrevented = Effects.Pipeline {
                val cards = gather(CardSource.TopOfLibrary(DynamicAmounts.preventedDamage()))
                exile(cards)
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "295"
        artist = "D. Alexander Gregory"
        flavorText = "\"The protection offered comes at a price. How numerous are your kin?\"\n—Purraj of Urborg"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1f46aea3-ea00-46c4-b207-522ceeeae68b.jpg?1783947044"
        ruling("2004-10-04", "If you do not have enough cards in your library, the damage is still prevented and all the cards in your library are exiled.")
    }
}
