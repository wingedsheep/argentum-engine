package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val DregsOfSorrow = card("Dregs of Sorrow") {
    manaCost = "{X}{4}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy X target nonblack creatures. Draw X cards."

    spell {
        target = TargetObject(
            filter = TargetFilter.Creature.notColor(Color.BLACK),
            dynamicMinCount = DynamicAmounts.xValue(),
            dynamicMaxCount = DynamicAmounts.xValue()
        )
        effect = Effects.ForEachTarget(Effects.Destroy(EffectTarget.ContextTarget(0))) then Effects.DrawCards(DynamicAmounts.xValue())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "131"
        artist = "Thomas Gianni"
        flavorText = "Crovax gazed upon the dead, and for one dark moment he saw a banquet."
        imageUri = "https://cards.scryfall.io/normal/front/8/0/80e4203a-ff11-4075-a03a-11448779b413.jpg?1783946640"
        ruling("2004-10-04", "X can be zero.")
    }
}
