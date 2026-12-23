package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val GlacialCrevasses = card("Glacial Crevasses") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Sacrifice a snow Mountain: Prevent all combat damage that would be dealt this turn."

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Land.withSubtype(Subtype.MOUNTAIN).snow())
        effect = Effects.PreventAllCombatDamage()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "187"
        artist = "Mike Raabe"
        flavorText = "\"We were chasing Lim-Dûl when the ridge in front of us suddenly crumbled. I can't believe it was mere coincidence.\"\n—Lucilde Fiksdotter, Leader of the Order of the White Shield"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/2726b192-f239-470b-8ad6-69887405e7f9.jpg?1783947489"
    }
}
