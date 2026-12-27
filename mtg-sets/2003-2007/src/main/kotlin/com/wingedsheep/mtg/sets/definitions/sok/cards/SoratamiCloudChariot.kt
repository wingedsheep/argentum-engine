package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SoratamiCloudChariot = card("Soratami Cloud Chariot") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}: Target creature you control gains flying until end of turn.\n" +
        "{2}: Prevent all combat damage that would be dealt to and dealt by target creature you control this turn."

    activatedAbility {
        cost = Costs.Mana("{2}")
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.GrantKeyword(Keyword.FLYING, t)
    }

    activatedAbility {
        cost = Costs.Mana("{2}")
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.PreventCombatDamageToAndBy(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "160"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/25e6129a-fa5c-4e27-a4d4-cbde7392164b.jpg?1783944132"
    }
}
