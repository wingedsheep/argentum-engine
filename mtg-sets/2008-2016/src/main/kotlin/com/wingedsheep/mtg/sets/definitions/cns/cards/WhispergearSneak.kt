package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.Rarity

val WhispergearSneak = card("Whispergear Sneak") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 1
    toughness = 1
    oracleText = "Draft this card face up.\n" +
        "During the draft, you may turn this card face down. If you do, look at any unopened booster pack in the draft or any booster pack not being looked at by another player."

    draftAbility = DraftAbility.WHISPERGEAR_SNEAK

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "64"
        artist = "Jesper Ejsing"
        flavorText = "Spy for today. Plan for tomorrow."
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e36074e7-d173-44a1-bde3-9a89293467b1.jpg?1783939367"
        ruling("2014-05-29", "If you look at a booster pack that is being drafted during the current draft round, you may do so after a player has drafted a card from that booster pack and before the next player has been passed the cards. As a courtesy, you may inform the player currently looking at the booster pack that you'll be looking at it next, before it's passed to the next player.")
        ruling("2014-05-29", "If you use Whispergear Sneak during the first draft round to look at an unopened booster pack, the owner of that booster pack doesn't have to \"open\" that booster pack for the next draft round, although they may do so.")
        ruling("2014-05-29", "If you look at a booster pack not being drafted during the current draft round, open that booster pack, look at the cards, and return them in a face-down pile.")
    }
}
