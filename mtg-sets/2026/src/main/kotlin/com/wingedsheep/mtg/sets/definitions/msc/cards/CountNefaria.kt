package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostGating
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val CountNefaria = card("Count Nefaria") {
    manaCost = "{6}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Villain"
    power = 6
    toughness = 6
    oracleText = "This spell costs {3} less to cast if you've sacrificed a permanent this turn.\n" +
        "Flying"

    keywords(Keyword.FLYING)

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGeneric(3),
            gating = CostGating.OnlyIf(Conditions.YouSacrificedPermanentsThisTurn())
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "651"
        artist = "Rimas Valeikis"
        flavorText = "\"If I already possess so much, what more could I want? Why, the rest of it, of course!\""
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06fe30ef-75bb-43aa-827c-234dcf57eb6d.jpg?1783903064"
    }
}
