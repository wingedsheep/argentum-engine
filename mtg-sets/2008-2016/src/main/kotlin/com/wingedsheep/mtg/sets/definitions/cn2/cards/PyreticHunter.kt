package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.dsl.DynamicAmounts

val PyreticHunter = card("Pyretic Hunter") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Cat"
    power = 0
    toughness = 0
    oracleText = "Reveal this card as you draft it and note how many cards you've drafted this draft round, including this card.\n" +
        "Menace (This creature can't be blocked except by two or more creatures.)\n" +
        "This creature enters with X +1/+1 counters on it, where X is the highest number you noted for cards named Pyretic Hunter."

    draftAbility = DraftAbility.PYRETIC_HUNTER

    keywords(Keyword.MENACE)

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.draftCount(DraftAbility.PYRETIC_HUNTER)))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "56"
        artist = "Richard Wright"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0f17be2c-f8c7-41b3-b8fa-30b9e4e826c9.jpg?1783937347"
        ruling("2016-08-23", "For example, if you draft Pyretic Hunter as the third card in a draft round and then another one as the fourth card in a draft round, each will enter the battlefield with four +1/+1 counters.")
        ruling("2016-08-23", "If Pyretic Hunter enters the battlefield under your control, but you didn't draft one, the highest noted number is considered to be 0. It will enter with zero +1/+1 counters and will be put into its owner's graveyard (unless something else is raising its toughness).")
    }
}
