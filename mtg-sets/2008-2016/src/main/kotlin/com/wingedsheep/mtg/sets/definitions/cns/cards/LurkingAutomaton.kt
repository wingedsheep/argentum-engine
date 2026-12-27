package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.dsl.DynamicAmounts

val LurkingAutomaton = card("Lurking Automaton") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 0
    toughness = 0
    oracleText = "Reveal this card as you draft it and note how many cards you've drafted this draft round, including this card.\n" +
        "This creature enters with X +1/+1 counters on it, where X is the highest number you noted for cards named Lurking Automaton."

    draftAbility = DraftAbility.LURKING_AUTOMATON

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.draftCount(DraftAbility.LURKING_AUTOMATON)))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "63"
        artist = "Yeong-Hao Han"
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e052a306-2bcd-4dcd-b41d-fa886227dab6.jpg?1783939368"
        ruling("2014-05-29", "For example, if you draft Lurking Automaton as the third card in a draft round and then another one as the sixth card in a draft round, each Lurking Automaton that enters the battlefield under your control does so with six +1/+1 counters on it.")
        ruling("2014-05-29", "If a Lurking Automaton owned by another player enters the battlefield under your control, the number of counters it enters with will be based on the highest number you noted as you drafted a card named Lurking Automaton, not as its owner did. Unless you also drafted Lurking Automaton, this will be considered 0.")
    }
}
