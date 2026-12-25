package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val Wavesifter = card("Wavesifter") {
    manaCost = "{3}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Creature — Elemental"
    power = 3
    toughness = 2
    oracleText = "Flying\n" +
        "When this creature enters, investigate twice. (To investigate, create a Clue token. It's an " +
        "artifact with \"{2}, Sacrifice this token: Draw a card.\")\n" +
        "Evoke {G}{U} (You may cast this spell for its evoke cost. If you do, it's sacrificed when it " +
        "enters.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Investigate(2)
    }

    keywordAbility(KeywordAbility.evoke("{G}{U}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "217"
        artist = "Nils Hamm"
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0a269277-7f4e-40de-a2b4-53aa50cfd665.jpg?1783926808"
        ruling("2021-06-18", "The tokens are normal artifacts. For example, one can be sacrificed to activate the ability of Breya's Apprentice and one can be the target of Break Ties.")
        ruling("2021-06-18", "The token is named Clue Token and has the artifact subtype Clue. Clue isn't a creature type.")
        ruling("2021-06-18", "You can't sacrifice a Clue to activate its own ability and also to activate another ability that requires sacrificing a Clue (or any artifact) as a cost, such as that of Lonis, Cryptozoologist.")
    }
}
