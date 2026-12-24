package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val FontOfMagic = card("Font of Magic") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Instant and sorcery spells you cast cost {1} less to cast for each time you've cast a commander " +
        "from the command zone this game."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Instant or GameObjectFilter.Sorcery),
            modification = CostModification.ReduceGenericBy(CostReductionSource.Dynamic(DynamicAmounts.commanderCastCount()))
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "71"
        artist = "Francis Tneh"
        flavorText = "Warnis had always felt a glimmer of potential within herself, flickering just out of reach. That night, as the cultists attacked, it became a torrent of power that was hers to command."
        imageUri = "https://cards.scryfall.io/normal/front/1/3/137ee879-bbc3-4e11-b103-3cc604867b1c.jpg?1783922788"
        ruling("2022-06-10", "This includes Backgrounds that are your commander.")
    }
}
