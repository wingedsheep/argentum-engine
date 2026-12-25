package com.wingedsheep.mtg.sets.definitions.eoc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LongRangeSensor = card("Long-Range Sensor") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Artifact"
    oracleText = "Whenever you attack a player, put a charge counter on this artifact.\n" +
        "{1}, Remove two charge counters from this artifact: Discover 4. Activate only as a sorcery. " +
        "(Exile cards from the top of your library until you exile a nonland card with mana value 4 or " +
        "less. Cast it without paying its mana cost or put it into your hand. Put the rest on the bottom " +
        "in a random order.)"

    triggeredAbility {
        trigger = Triggers.you.attacksAPlayer()
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.RemoveCounterFromSelf(CounterType.CHARGE, 2))
        effect = Effects.Discover(4)
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Artur Treffner"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7bc56147-9920-401d-8e4e-93d497e8b67a.jpg?1783906066"
        ruling("2025-07-25", "If you can’t cast the discovered card (perhaps because there are no legal targets for the spell), you’ll put it into your hand.")
        ruling("2025-07-25", "Long-Range Sensor’s first ability will trigger once for each player you attack.")
        ruling("2025-07-25", "If you discover an adventurer card, split card, or modal double-faced card, you might be able to cast that card with either set of characteristics depending on the effect’s discover value. For example, if you discover 4 and reveal Galvanic Giant (an adventurer card from Wilds of Eldraine with a mana value of 4), you could cast Galvanic Giant, but not Storm Reading (its Adventure, which has a mana value of 7). If you discover 7 and reveal Galvanic Giant, you could cast either Galvanic Giant or Storm Reading.")
        ruling("2025-07-25", "The mana value of a split card is determined by the combined mana cost of its two halves. If discover allows you to cast a split card, you may cast either half (as long as its mana value is less than or equal to the effect’s discover value) but not both halves.")
        ruling("2025-07-25", "You exile the cards face up. All players will be able to see them.")
        ruling("2025-07-25", "If you cast a spell “without paying its mana cost,” you can’t choose to cast it for any alternative costs. You can, however, pay additional costs. If the spell has any mandatory additional costs, you must pay those to cast it.")
        ruling("2025-07-25", "When you discover, you must exile cards. The only optional part of the ability is whether you cast the exiled card or put it into your hand.")
        ruling("2025-07-25", "If the discovered card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
    }
}
