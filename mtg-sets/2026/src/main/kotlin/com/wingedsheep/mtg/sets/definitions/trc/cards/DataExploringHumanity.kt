package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val DataExploringHumanity = card("Data, Exploring Humanity") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Artifact Creature — Android Scientist"
    power = 4
    toughness = 4
    oracleText = "Seek out — Whenever you draw your second card each turn, discover 4. (Exile cards from the top of " +
        "your library until you exile a nonland card with mana value 4 or less. Cast it without paying its " +
        "mana cost or put it into your hand. Put the rest on the bottom in a random order.)"

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        effect = Effects.Discover(4)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Borja Pindado"
        flavorText = "\"I am superior in many ways, but I would gladly give it up to be human.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2c769fc2-b234-4bb2-aac0-1373e6ad07d3.jpg?1794299915"
        ruling("2026-10-07", "You exile the cards face up. All players will be able to see them.")
        ruling("2026-10-07", "When you discover, you must exile cards. The only optional part of the ability is whether you cast the exiled card or put it into your hand.")
        ruling("2026-10-07", "If you can't cast the discovered card (perhaps because there are no legal targets for the spell), you'll put it into your hand.")
        ruling("2026-10-07", "If the discovered card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2026-10-07", "If you cast a spell \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the spell has any mandatory additional costs, you must pay those to cast it.")
        ruling("2026-10-07", "The mana value of a split card is determined by the combined mana cost of its two halves. If discover allows you to cast a split card, you may cast either half (as long as its mana value is less than or equal to the effect's discover value) but not both halves.")
        ruling("2026-10-07", "A permanent with a seek out ability doesn't need to have been under your control when the first card is drawn for its ability to trigger. As long as you control it when you draw your second card in a turn, that ability will trigger.")
        ruling("2026-10-07", "If you discover an adventurer card, omen card, split card, or modal double-faced card, you might be able to cast that card with either set of characteristics depending on the effect's discover value. For example, if you discover 4 and reveal Galvanic Giant (an adventurer card from Wilds of Eldraine with a mana value of 4), you could cast Galvanic Giant, but not Storm Reading (its Adventure, which has a mana value of 7). If you discover 7 and reveal Galvanic Giant, you could cast either Galvanic Giant or Storm Reading.")
    }
}
