package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val FunnelWebRecluse = card("Funnel-Web Recluse") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spider"
    power = 3
    toughness = 5
    oracleText = "Reach\n" +
        "Morbid — When this creature enters, if a creature died this turn, investigate. (Create a Clue token. It's an artifact with \"{2}, Sacrifice this token: Draw a card.\")"

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.CreatureDiedThisTurn
        effect = Effects.Investigate()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "161"
        artist = "Milivoj Ćeran"
        flavorText = "It thrives on a steady diet of hastily disposed-of evidence."
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b486c9cf-b0a6-44a4-b4c1-b3f5eed6c294.jpg?1783926831"
        ruling("2021-06-18", "You can't sacrifice a Clue to activate its own ability and also to activate another ability that requires sacrificing a Clue (or any artifact) as a cost, such as that of Lonis, Cryptozoologist.")
        ruling("2021-06-18", "The token is named Clue Token and has the artifact subtype Clue. Clue isn't a creature type.")
        ruling("2021-06-18", "The tokens are normal artifacts. For example, one can be sacrificed to activate the ability of Breya's Apprentice and one can be the target of Break Ties.")
    }
}
