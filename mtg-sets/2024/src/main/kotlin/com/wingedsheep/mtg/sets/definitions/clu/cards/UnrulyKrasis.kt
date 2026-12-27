package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val UnrulyKrasis = card("Unruly Krasis") {
    manaCost = "{1}{G}{U}"
    colorIdentity = "GU"
    typeLine = "Creature — Shark Octopus Lizard"
    power = 4
    toughness = 4
    oracleText = "Trample\n" +
        "Whenever this creature attacks, you may have the base power and toughness of another target creature you control become X/X until end of turn, where X is this creature's power.\n" +
        "{3}{G}{U}: Adapt 3. (If this creature has no +1/+1 counters on it, put three +1/+1 counters on it.)"

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        optional = true
        val creature = target(TargetFilter.OtherCreatureYouControl)
        val power = DynamicAmounts.sourcePower()
        effect = Effects.SetBasePowerAndToughness(power, power, creature)
    }

    activatedAbility {
        cost = Costs.Mana("{3}{G}{U}")
        effect = Effects.Adapt(3)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50"
        artist = "Billy Christian"
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a3b1b58d-b7f1-404f-aec6-b19cef4bebbd.jpg?1783912568"
        ruling("2024-02-02", "Unruly Krasis's second ability will overwrite any previous effects that set the creature's power and toughness to specific numbers. Effects that otherwise modify its power and toughness will still apply no matter when they took effect. The same is true for +1/+1 counters.")
        ruling("2024-02-02", "You can always activate an ability that will cause a creature to adapt. As that ability resolves, if the creature has a +1/+1 counter on it for any reason, you simply won't put any +1/+1 counters on it.")
        ruling("2024-02-02", "The value of X is determined only once, as Unruly Krasis's second ability resolves. Further changes to Unruly Krasis's power that turn won't cause the target creature's base power and toughness to change.")
        ruling("2024-02-02", "If a creature somehow loses all of its +1/+1 counters, it can adapt again and get more +1/+1 counters.")
    }
}
