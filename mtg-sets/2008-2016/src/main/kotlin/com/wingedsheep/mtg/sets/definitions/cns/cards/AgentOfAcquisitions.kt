package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.Rarity

val AgentOfAcquisitions = card("Agent of Acquisitions") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 2
    toughness = 1
    oracleText = "Draft this card face up.\n" +
        "Instead of drafting a card from a booster pack, you may draft each card in that booster pack, one at a time. If you do, turn this card face down and you can't draft cards for the rest of this draft round. (You may look at booster packs passed to you.)"

    draftAbility = DraftAbility.AGENT_OF_ACQUISITIONS

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "54"
        artist = "Eytan Zana"
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c57def6f-cc2a-4aec-927b-6a561d9fa7a1.jpg?1783939369"
        ruling("2014-05-29", "The second ability of Agent of Acquisitions works only if you're drafting a card. For example, if you've already used one Agent of Acquisitions in a draft round, you can't use a second Agent of Acquisitions later in that same draft round.")
        ruling("2014-05-29", "You choose the order the cards in that booster pack are drafted. In many cases this won't matter, but it could be relevant if one of the cards cares about when it was drafted or what the next card you draft is.")
    }
}
