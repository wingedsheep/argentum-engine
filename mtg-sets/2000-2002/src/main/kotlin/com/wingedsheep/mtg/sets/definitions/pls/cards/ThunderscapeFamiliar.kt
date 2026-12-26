package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val ThunderscapeFamiliar = card("Thunderscape Familiar") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Kavu"
    power = 1
    toughness = 1
    oracleText = "First strike\n" +
        "Black spells and green spells you cast cost {1} less to cast."

    keywords(Keyword.FIRST_STRIKE)

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any.withAnyColor(Color.BLACK, Color.GREEN)),
            modification = CostModification.ReduceGeneric(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "76"
        artist = "Daren Bader"
        flavorText = "Thunderscape masters release familiars to help guide their apprentices down the thunderscape path."
        imageUri = "https://cards.scryfall.io/normal/front/2/6/26c9c0aa-9412-4320-aaee-e05369b8bc7b.jpg?1783945614"
        ruling("2004-10-04", "If a spell is both black and green, you pay {1} less, not {2} less.")
        ruling("2004-10-04", "The generic X cost is still considered generic even if there is a requirement that a specific color be used for it. For example, “only black mana can be spent this way”. This distinction is important for effects which reduce the generic portion of a spell’s cost.")
        ruling("2004-10-04", "This can lower the cost to zero, but not below zero.")
        ruling("2004-10-04", "The effect is cumulative.")
        ruling("2004-10-04", "The lower cost is not optional like with some other cost reducers.")
        ruling("2004-10-04", "Can never affect the colored part of the cost.")
        ruling("2004-10-04", "If this card is sacrificed to pay part of a spell’s cost, the cost reduction still applies.")
    }
}
