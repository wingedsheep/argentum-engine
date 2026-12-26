package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement

/**
 * Krosan Verge
 * Land
 * This land enters tapped.
 * {T}: Add {C}.
 * {2}, {T}, Sacrifice this land: Search your library for a Forest card and a Plains card, put them onto the battlefield tapped, then shuffle.
 */
val KrosanVerge = card("Krosan Verge") {
    manaCost = ""
    colorIdentity = ""
    typeLine = "Land"
    val search = "Search your library for a Forest card and a Plains card, put them onto the battlefield tapped, then shuffle."
    oracleText = "This land enters tapped.\n{T}: Add {C}.\n{2}, {T}, Sacrifice this land: $search"
    replacementEffect(EntersTapped())
    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.Pipeline(descriptionOverride = search) {
            val lands = gather(
                CardSource.FromZone(Zone.LIBRARY),
                search = true,
            )
            // A dual land can fill either slot, never both. Pick both before moving either.
            val afterForest = chooseUpToSplit(
                1, lands, filter = Filters.ForestCard, showAllCards = true,
                prompt = "Choose a Forest card to put onto the battlefield tapped",
            ).remainder
            val left = chooseUpToSplit(
                1, afterForest, filter = Filters.PlainsCard, showAllCards = true,
                prompt = "Choose a Plains card to put onto the battlefield tapped",
            ).remainder
            move(exclude(lands, left), CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped))
            run(Effects.ShuffleLibrary())
            run(Effects.EmitLibrarySearched())
        }
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "141"
        artist = "Tony Szczudlo"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/bae25abc-22c2-436d-9e08-f123543a0911.jpg"
    }
}
