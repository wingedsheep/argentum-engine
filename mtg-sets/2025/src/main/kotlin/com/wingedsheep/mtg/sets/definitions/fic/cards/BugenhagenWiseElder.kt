package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

val BugenhagenWiseElder = card("Bugenhagen, Wise Elder") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Shaman"
    power = 1
    toughness = 3
    oracleText = "Reach\n" +
        "At the beginning of your upkeep, if you control a creature with power 7 or greater, draw a card.\n" +
        "{T}: Add one mana of any color."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.YouControl(GameObjectFilter.Creature.powerAtLeast(7))
        effect = Effects.DrawCards(1)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "66"
        artist = "Racrufi"
        flavorText = "\"I've been thinking if there was anything we could do to help a planet already in misery...\""
        imageUri = "https://cards.scryfall.io/normal/front/9/9/99155fae-507a-4eab-918a-bdee021e2262.jpg?1783906352"
        ruling("2025-06-06", "Bugenhagen's second ability checks at the moment it would trigger to see if you control a creature with power 7 or greater. If you don't, the ability won't trigger at all. If it does trigger, the ability will check again as it tries to resolve. If you don't control a creature with power 7 or greater at that time, the ability won't resolve and none of its effects will happen.")
    }
}
