package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val HelmOfAwakening = card("Helm of Awakening") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Spells cost {1} less to cast."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.AnyCaster(GameObjectFilter.Any),
            modification = CostModification.ReduceGeneric(1)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "145"
        artist = "Adam Rex"
        flavorText = "\"This little prize will cover your head, your spells, your bets, and your behind!\"\n—Pashad ibn Asim, Suq'Ata trader"
        imageUri = "https://cards.scryfall.io/normal/front/4/1/41bba882-39b8-42db-9a01-54c6712b8019.jpg?1783946974"
        ruling("2004-10-04", "The generic X cost is still considered generic even if there is a requirement that a specific color be used for it. For example, “only black mana can be spent this way”. This distinction is important for effects which reduce the generic portion of a spell's cost.")
        ruling("2004-10-04", "This can lower the cost to zero, but not below zero.")
        ruling("2004-10-04", "The effect is cumulative.")
        ruling("2004-10-04", "The lower cost is not optional like with some other cost reducers.")
        ruling("2004-10-04", "Can never affect the colored part of the cost.")
        ruling("2004-10-04", "If this card is sacrificed to pay part of a spell's cost, the cost reduction still applies.")
    }
}
