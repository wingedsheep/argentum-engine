package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val ThornscapeFamiliar = card("Thornscape Familiar") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Insect"
    power = 2
    toughness = 1
    oracleText = "Red spells and white spells you cast cost {1} less to cast."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any.withAnyColor(Color.RED, Color.WHITE)),
            modification = CostModification.ReduceGeneric(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "95"
        artist = "Heather Hudson"
        flavorText = "Blessed with many options, Thornscape masters favor scarabs as familiars."
        imageUri = "https://cards.scryfall.io/normal/front/7/6/76c6e426-6165-4f8e-8766-de768ae13452.jpg?1783945609"
        ruling("2004-10-04", "If a spell is both red and white, you pay {1} less, not {2} less.")
        ruling("2004-10-04", "The generic X cost is still considered generic even if there is a requirement that a specific color be used for it. For example, “only black mana can be spent this way”. This distinction is important for effects which reduce the generic portion of a spell’s cost.")
        ruling("2004-10-04", "This can lower the cost to zero, but not below zero.")
        ruling("2004-10-04", "The effect is cumulative.")
        ruling("2004-10-04", "The lower cost is not optional like with some other cost reducers.")
        ruling("2004-10-04", "Can never affect the colored part of the cost.")
        ruling("2004-10-04", "If this card is sacrificed to pay part of a spell’s cost, the cost reduction still applies.")
    }
}
