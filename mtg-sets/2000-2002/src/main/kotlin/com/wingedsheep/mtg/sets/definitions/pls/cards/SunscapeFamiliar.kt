package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val SunscapeFamiliar = card("Sunscape Familiar") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Wall"
    power = 0
    toughness = 3
    oracleText = "Defender (This creature can't attack.)\n" +
        "Green spells and blue spells you cast cost {1} less to cast."

    keywords(Keyword.DEFENDER)

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any.withAnyColor(Color.GREEN, Color.BLUE)),
            modification = CostModification.ReduceGeneric(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "17"
        artist = "Brian Despain"
        flavorText = "The spirits of fallen battlemages can serve their guilds as familiars by joining with any physical form."
        imageUri = "https://cards.scryfall.io/normal/front/9/6/9621f341-bf85-4b77-bf19-2fb013b4c955.jpg?1783945627"
        ruling("2004-10-04", "If a spell is both green and blue, you pay {1} less, not {2} less.")
        ruling("2004-10-04", "The generic X cost is still considered generic even if there is a requirement that a specific color be used for it. For example, “only black mana can be spent this way”. This distinction is important for effects which reduce the generic portion of a spell’s cost.")
        ruling("2004-10-04", "This can lower the cost to zero, but not below zero.")
        ruling("2004-10-04", "The effect is cumulative.")
        ruling("2004-10-04", "The lower cost is not optional like with some other cost reducers.")
        ruling("2004-10-04", "Can never affect the colored part of the cost.")
        ruling("2004-10-04", "If this card is sacrificed to pay part of a spell’s cost, the cost reduction still applies.")
    }
}
