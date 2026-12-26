package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HauntedCrossroads = card("Haunted Crossroads") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "{B}: Put target creature card from your graveyard on top of your library."

    activatedAbility {
        cost = Costs.Mana("{B}")
        val t = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.PutOnTopOfLibrary(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "138"
        artist = "Carl Critchlow"
        flavorText = "It seemed as if no one wanted them to reach the Henge of Ramos—not even the dead."
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3c065cae-1ed5-445e-ace3-e81cf4c773de.jpg?1783945951"
    }
}
