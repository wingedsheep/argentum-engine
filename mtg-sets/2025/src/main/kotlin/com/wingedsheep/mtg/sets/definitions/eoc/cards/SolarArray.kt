package com.wingedsheep.mtg.sets.definitions.eoc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

val SolarArray = card("Solar Array") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Add one mana of any color. When you next cast an artifact spell this turn, that spell gains " +
        "sunburst. (If it's a creature, it enters with a +1/+1 counter on it for each color of mana spent " +
        "to cast it. Otherwise, it enters with that many charge counters on it.)"

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana() then Effects.CreateDelayedTrigger(
            trigger = Triggers.you.casts(GameObjectFilter.Artifact),
            fireOnce = true,
            effect = Effects.GrantKeywordToSpell(Keyword.SUNBURST)
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Sergey Glushakov"
        flavorText = "Sothera collapses, but its light is not yet gone."
        imageUri = "https://cards.scryfall.io/normal/front/0/3/03c45b66-ddc7-43f8-95d0-fe2ad743b3a4.jpg?1783906061"
        ruling("2025-07-25", "If a spell has multiple instances of sunburst, each one applies. For example, if you activate the abilities of two Solar Arrays and then cast Selfcraft Mechan (an artifact creature), it will have two instances of sunburst and will thus enter with two +1/+1 counters on it for each color of mana spent to cast it.")
        ruling("2025-07-25", "The five colors are white, blue, black, red, and green. Colorless is not a color.")
        ruling("2025-07-25", "Sunburst checks what mana was actually spent to cast the spell. If an effect allows you to spend mana “as though it were” mana of any color or type, that allows you to spend mana you couldn’t otherwise spend, but it doesn’t change what mana you spent to cast the spell.")
    }
}
