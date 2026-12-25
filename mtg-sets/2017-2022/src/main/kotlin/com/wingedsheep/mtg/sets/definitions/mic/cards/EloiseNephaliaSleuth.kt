package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val EloiseNephaliaSleuth = card("Eloise, Nephalia Sleuth") {
    manaCost = "{3}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Human Rogue"
    power = 4
    toughness = 4
    oracleText = "Whenever another creature you control dies, investigate. (Create a Clue token. It's an artifact " +
        "with \"{2}, Sacrifice this token: Draw a card.\")\n" +
        "Whenever you sacrifice a token, surveil 1. (Look at the top card of your library. You may put " +
        "that card into your graveyard.)"

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl()).dies()
        effect = Effects.Investigate()
    }

    triggeredAbility {
        trigger = Triggers.you.sacrifices(GameObjectFilter.Any.token())
        effect = Patterns.Library.surveil(1)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "3"
        artist = "Jarel Threat"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf81da34-4c2b-4e54-a60b-46ab41f72431.jpg?1783925384"
        ruling("2021-09-24", "If you create a token that's a copy of Eloise and both are legendary, you will choose either the token or the original Eloise to keep and put the other into the graveyard. This is not the same as sacrificing it. Putting the token into the graveyard won't cause nontoken Eloise's last ability to trigger.")
        ruling("2021-09-24", "If you sacrifice a Clue token, Eloise's last ability will trigger in response. You'll surveil before drawing the card.")
        ruling("2021-09-24", "Eloise's last ability triggers whenever you sacrifice any token for any reason, not just whenever you sacrifice Clue tokens.")
    }
}
