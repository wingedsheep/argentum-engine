package com.wingedsheep.mtg.sets.definitions.spe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val TheMaryJanes = card("The Mary Janes") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Bard Performer"
    power = 3
    toughness = 3
    oracleText = "This spell costs {1} less to cast for each creature that attacked this turn.\n" +
        "Menace (This creature can't be blocked except by two or more creatures.)"

    keywords(Keyword.MENACE)

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.CreaturesThatAttackedThisTurn()
            ),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "15"
        artist = "Toni Infante"
        flavorText = "\"You gotta FACE IT TIGER! FACE IT TIGER!\"\n—\"Face It Tiger\""
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88ede451-65c2-4169-b7a1-34edfc4e92ce.jpg?1783905369"
    }
}
