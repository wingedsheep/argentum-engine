package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Peacekeeper = card("Peacekeeper") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human"
    power = 1
    toughness = 1
    oracleText = "At the beginning of your upkeep, sacrifice this creature unless you pay {1}{W}.\n" +
        "Creatures can't attack."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(cost = Costs.pay.Mana("{1}{W}"), suffer = SacrificeSelfEffect)
        description = "At the beginning of your upkeep, sacrifice this creature unless you pay {1}{W}."
    }

    staticAbility { ability = CantAttack(GroupFilter.AllCreatures) }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Donato Giancola"
        flavorText = "\"I have always imagined my mother as such a woman, strong and wise.\"\n—Sisay, journal"
        imageUri = "https://cards.scryfall.io/normal/front/5/9/592a5683-5f2f-4933-9fc3-5f7773f72f93.jpg?1783946746"
        ruling("2008-04-01", "When the ability resolves, you choose whether to sacrifice the creature or perform the other action. If you can’t perform the other action, then you must sacrifice the creature.")
        ruling("2008-04-01", "If the creature is no longer on the battlefield when the ability resolves, you may still perform the action if you want.")
        ruling("2008-04-01", "Peacekeeper’s ability doesn’t cause the combat phase or the declare attackers step to be skipped.")
    }
}
