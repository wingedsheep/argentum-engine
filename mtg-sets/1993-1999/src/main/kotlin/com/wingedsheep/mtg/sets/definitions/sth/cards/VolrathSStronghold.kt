package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val VolrathSStronghold = card("Volrath's Stronghold") {
    colorIdentity = "B"
    typeLine = "Legendary Land"
    oracleText = "{T}: Add {C}.\n" +
        "{1}{B}, {T}: Put target creature card from your graveyard on top of your library."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.Tap)
        val t = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.PutOnTopOfLibrary(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "143"
        artist = "Kev Walker"
        flavorText = "The seed of a world's evil."
        imageUri = "https://cards.scryfall.io/normal/front/4/3/43bf015b-152e-4d67-b773-e75fb2487a32.jpg?1783946535"
    }
}
