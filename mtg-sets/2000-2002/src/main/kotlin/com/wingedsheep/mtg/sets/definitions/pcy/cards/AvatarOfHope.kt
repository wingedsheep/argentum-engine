package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanBlockAnyNumber
import com.wingedsheep.sdk.scripting.CostGating
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val AvatarOfHope = card("Avatar of Hope") {
    manaCost = "{6}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Avatar"
    power = 4
    toughness = 9
    oracleText = "If you have 3 or less life, this spell costs {6} less to cast.\n" +
        "Flying\n" +
        "This creature can block any number of creatures."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGeneric(6),
            gating = CostGating.OnlyIf(Conditions.LifeAtMost(3))
        )
    }

    staticAbility {
        ability = CanBlockAnyNumber()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "rk post"
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7eec03a2-c62b-4e55-ae9d-edc30a9ad5f4.jpg?1783945799"
        ruling("2004-10-04", "The mana value of this card is still 8, even if you only pay {W}{W} to cast it.")
    }
}
