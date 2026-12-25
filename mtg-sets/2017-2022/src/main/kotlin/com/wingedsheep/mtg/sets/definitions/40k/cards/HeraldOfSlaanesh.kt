package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val HeraldOfSlaanesh = card("Herald of Slaanesh") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Demon"
    power = 2
    toughness = 2
    oracleText = "Locus of Slaanesh — Demon spells you cast cost {2} less to cast.\n" +
        "Other Demons you control have haste."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any.withSubtype("Demon")),
            modification = CostModification.ReduceGeneric(2)
        )
    }

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Demon"), excludeSelf = true))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "77"
        artist = "Alexander Mokhov"
        flavorText = "\"I can show you indulgence without regret, delight without boundaries, gratifications beyond count.\"\n—Sha'ris, Deacon of Lust"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/04a1852a-9b23-4834-852e-b018df88f497.jpg?1783920889"
        ruling("2022-10-07", "Herald of Slaanesh's first ability only reduces the generic mana component of costs. It cannot reduce the cost of colored mana components.")
    }
}
