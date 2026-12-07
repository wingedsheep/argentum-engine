package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Naya Sojourners
 * {2}{R}{G}{W}
 * Creature — Elf Shaman
 * 5/3
 * When you cycle this card and when this creature dies, you may put a +1/+1 counter on target
 * creature.
 * Cycling {2}{G}
 *
 * The oracle's "and when" is two triggers sharing one effect: [Triggers.self.isCycled] and
 * [Triggers.self.dies].
 */
val NayaSojourners = card("Naya Sojourners") {
    manaCost = "{2}{R}{G}{W}"
    colorIdentity = "GRW"
    typeLine = "Creature — Elf Shaman"
    power = 5
    toughness = 3
    oracleText = "When you cycle this card and when this creature dies, you may put a +1/+1 counter on " +
        "target creature.\n" +
        "Cycling {2}{G} ({2}{G}, Discard this card: Draw a card.)"

    keywordAbility(KeywordAbility.cycling("{2}{G}"))

    triggeredAbility {
        trigger = Triggers.self.isCycled()
        val creature = target(TargetFilter.Creature)
        effect = Effects.May(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature))
        description = "When you cycle this card, you may put a +1/+1 counter on target creature."
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        val creature = target(TargetFilter.Creature)
        effect = Effects.May(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature))
        description = "When this creature dies, you may put a +1/+1 counter on target creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "122"
        artist = "John Avon"
        flavorText = "The elves had entered a land like an open grave—an act of fortitude or folly?"
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e2de336-8c61-45b1-affd-6322530b91ca.jpg"
    }
}
