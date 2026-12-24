package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AngelOfTheDireHour = card("Angel of the Dire Hour") {
    manaCost = "{5}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    power = 5
    toughness = 4
    oracleText = "Flash\n" +
        "Flying\n" +
        "When this creature enters, if you cast it from your hand, exile all attacking creatures."

    keywords(Keyword.FLASH, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouCastIt(Zone.HAND)
        effect = Effects.ForEachInGroup(GroupFilter.AttackingCreatures, Effects.Exile(EffectTarget.IterationEntity))
        description = "When this creature enters, if you cast it from your hand, exile all attacking creatures."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "1"
        artist = "Jack Wang"
        flavorText = "She arrived like a meteorite, and the enemy fell in a shock wave of holy vengeance."
        imageUri = "https://cards.scryfall.io/normal/front/8/4/842a5729-8df4-448a-a763-14a48e5b504a.jpg?1783938874"
        ruling("2014-11-07", "If you cast Angel of the Dire Hour outside of combat, its triggered ability will trigger but have no effect.")
        ruling("2014-11-07", "If a spell or ability instructs you to put Angel of the Dire Hour onto the battlefield from your hand, that means you won’t have cast it, so its triggered ability won’t trigger.")
        ruling("2014-11-07", "Creatures that were declared as attackers or entered the battlefield attacking continue to be attacking creatures until the combat phase ends. It’s possible to exile all attacking creatures after they’ve dealt combat damage if you cast Angel of the Dire Hour during the combat damage step or end of combat step.")
    }
}
