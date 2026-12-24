package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WellOfIdeas = card("Well of Ideas") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, draw two cards.\n" +
        "At the beginning of each other player's draw step, that player draws an additional card.\n" +
        "At the beginning of your draw step, draw two additional cards."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(2)
        description = "When this enchantment enters, draw two cards."
    }

    triggeredAbility {
        trigger = Triggers.player(Player.EachOtherPlayer).beginningOf(Step.DRAW)
        effect = Effects.DrawCards(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
        description = "At the beginning of each other player's draw step, that player draws an additional card."
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.DRAW)
        effect = Effects.DrawCards(2)
        description = "At the beginning of your draw step, draw two additional cards."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Steve Prescott"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/54227dc5-ca00-4b23-9fb0-f1dd7ff5691a.jpg?1783938871"
    }
}
