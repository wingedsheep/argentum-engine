package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.ReduceEquipCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val BureauHeadmaster = card("Bureau Headmaster") {
    manaCost = "{R}{W}"
    colorIdentity = "RW"
    typeLine = "Creature — Human Assassin"
    power = 2
    toughness = 2
    oracleText = "Equipment spells you cast cost {1} less to cast.\n" +
        "Equip abilities you activate cost {1} less to activate."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any.withSubtype(Subtype.EQUIPMENT)),
            modification = CostModification.ReduceGeneric(1),
        )
    }

    staticAbility {
        ability = ReduceEquipCost(amount = 1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "296"
        artist = "Thanh Tuấn"
        flavorText = "\"Don't let our creed fade.\"\n—Tahira, the First Oath-Taker"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/58766566-6e19-4f74-bfce-5a61429ffaa9.jpg?1783910891"
        ruling("2024-07-05", "Some Equipment creature cards in other sets have reconfigure, a different ability that attaches them to a creature. Reconfigure is not an equip ability, and reconfigure costs are not reduced by Bureau Headmaster’s last ability. Equip variants or equip abilities with restrictions, like the “equip legendary creature” ability of Brotherhood Regalia, are still equip abilities, and their costs will be reduced by Bureau Headmaster’s last ability.")
        ruling("2024-07-05", "Bureau Headmaster’s last ability reduces only the amount of generic mana in equip abilities. For example, it will reduce an equip cost of {1} to {0}, but it will have no effect on an equip cost of {G}.")
    }
}
