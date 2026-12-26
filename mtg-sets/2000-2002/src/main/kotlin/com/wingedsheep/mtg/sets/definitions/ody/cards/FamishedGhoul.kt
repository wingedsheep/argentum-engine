package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FamishedGhoul = card("Famished Ghoul") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 3
    toughness = 2
    oracleText = "{1}{B}, Sacrifice this creature: Exile up to two target cards from a single graveyard."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.SacrificeSelf)
        targets(TargetFilter.CardInGraveyard, count = 2, optional = true, sameOwner = true)
        effect = Effects.Pipeline {
            exile(gather(CardSource.ChosenTargets))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "135"
        artist = "Adam Rex"
        flavorText = "Memories have distinct tastes. Its favorites are the sickly sweetness of lost love and the bitter smokiness of cruel murder."
        imageUri = "https://cards.scryfall.io/normal/front/e/4/e413b65a-700d-44eb-a880-5a0118d2ebac.jpg?1783945246"
    }
}
