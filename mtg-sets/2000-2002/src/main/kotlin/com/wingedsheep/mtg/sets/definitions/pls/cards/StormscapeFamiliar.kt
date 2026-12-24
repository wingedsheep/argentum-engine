package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

/**
 * Stormscape Familiar — Planeshift #36
 * {1}{U} · Creature — Bird · 1/1
 *
 * Flying
 * White spells and black spells you cast cost {1} less to cast.
 *
 * One cost reduction over "white or black", so a spell that is both costs {1} less, not {2} (ruling).
 */
val StormscapeFamiliar = card("Stormscape Familiar") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "White spells and black spells you cast cost {1} less to cast."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any.withAnyColor(Color.WHITE, Color.BLACK)),
            modification = CostModification.ReduceGeneric(1),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "36"
        artist = "Heather Hudson"
        flavorText = "Each Stormscape apprentice must hand-raise and train an owl before attaining the rank of master."
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4c831c42-77a0-4f4f-9628-ad630541cf66.jpg?1783945623"
        ruling(
            "2004-10-04",
            "If a spell is both white and black, you pay {1} less, not {2} less."
        )
        ruling(
            "2004-10-04",
            "The generic X cost is still considered generic even if there is a requirement that a specific " +
                "color be used for it. For example, \"only black mana can be spent this way\". This distinction is " +
                "important for effects which reduce the generic portion of a spell's cost."
        )
        ruling(
            "2004-10-04",
            "This can lower the cost to zero, but not below zero."
        )
        ruling(
            "2004-10-04",
            "The effect is cumulative."
        )
        ruling(
            "2004-10-04",
            "The lower cost is not optional like with some other cost reducers."
        )
        ruling(
            "2004-10-04",
            "Can never affect the colored part of the cost."
        )
        ruling(
            "2004-10-04",
            "If this card is sacrificed to pay part of a spell's cost, the cost reduction still applies."
        )
    }
}
