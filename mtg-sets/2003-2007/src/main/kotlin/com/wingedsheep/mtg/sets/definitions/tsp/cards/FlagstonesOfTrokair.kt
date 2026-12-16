package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Flagstones of Trokair
 * Legendary Land
 * {T}: Add {W}.
 * When Flagstones of Trokair is put into a graveyard from the battlefield, you may search your
 * library for a Plains card, put it onto the battlefield tapped, then shuffle.
 */
val FlagstonesOfTrokair = card("Flagstones of Trokair") {
    colorIdentity = "W"
    typeLine = "Legendary Land"
    oracleText = "{T}: Add {W}.\n" +
        "When Flagstones of Trokair is put into a graveyard from the battlefield, you may search your library for a Plains card, put it onto the battlefield tapped, then shuffle."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.WHITE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.May(
            Patterns.Library.searchLibrary(
                filter = GameObjectFilter.Land.withSubtype(Subtype.PLAINS),
                destination = SearchDestination.BATTLEFIELD,
                entersTapped = true
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "272"
        artist = "Rob Alexander"
        flavorText = "Dust-spiked winds eroded the stones, but the ground where they had stood still holds power."
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad23cd0e-6871-4ba6-b5bf-cfd14f8f71b2.jpg"
    }
}
