package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Wistful Thinking
 * {2}{U}
 * Sorcery
 * Target player draws two cards, then discards four cards.
 */
val WistfulThinking = card("Wistful Thinking") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Target player draws two cards, then discards four cards."

    spell {
        val player = target(Targets.Player)
        effect = Effects.DrawCards(2, player) then Effects.Discard(4, player)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "53"
        artist = "Brian Despain"
        flavorText = "\"To probe the wonders of the multiverse, to gaze upon worlds unspoiled by blade or spell . . . " +
            "it's enough to make one weep for the possibilities denied.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5031831-49ee-4c54-9200-448b8953f915.jpg"
    }
}
