package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RashkaTheSlayer = card("Rashka the Slayer") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Archer"
    power = 3
    toughness = 3
    oracleText = "Reach (This creature can block creatures with flying.)\n" +
        "Whenever Rashka blocks one or more black creatures, Rashka gets +1/+2 until end of turn."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked(GameObjectFilter.Creature.withColor(Color.BLACK), oncePerCombat = true)
        triggerRestriction = Conditions.SourceIsBlocking
        effect = Effects.ModifyStats(1, 2, EffectTarget.Self)
        description = "Whenever Rashka blocks one or more black creatures, Rashka gets +1/+2 until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "12"
        artist = "Christopher Rush"
        flavorText = "\"Rarely be the prey so haughty as to hunt the hunter.\"\n—Baron Sengir"
        imageUri = "https://cards.scryfall.io/normal/front/d/d/ddf30363-9db2-44c5-8c13-dbf1aaa8c86b.jpg?1783947301"
        ruling("2008-04-01", "This card now uses the Reach keyword ability to enable the blocking of flying creatures. This works because a creature with flying can only be blocked by creatures with flying or reach.")
        ruling("2004-10-04", "Gets the bonus only once even if it blocks more than one black creature.")
    }
}
