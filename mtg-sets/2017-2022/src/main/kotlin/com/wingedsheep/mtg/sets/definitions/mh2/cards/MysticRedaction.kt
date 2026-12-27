package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MysticRedaction = card("Mystic Redaction") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, scry 1.\n" +
        "Whenever you discard a card, each opponent mills two cards. (They put the top two cards of their library into their graveyard.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Scry(1)
    }

    triggeredAbility {
        trigger = Triggers.you.discards()
        effect = Patterns.Library.mill(2, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "53"
        artist = "Donato Giancola"
        flavorText = "\"I'm sorry, but this information is classified.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f2f6615e-194d-43aa-815a-34dca2ff4fea.jpg?1783926875"
        ruling("2021-06-18", "If Mystic Redaction's last ability triggers during the cleanup step because you are discarding due to maximum hand size, players will be able to respond to that ability. Then, when all players have passed priority in succession with the stack empty, a new cleanup step will occur.")
        ruling("2021-06-18", "The ability that defines Necrogoyf's power works in all zones, not just the battlefield. If Necrogoyf is in a graveyard, that ability will count itself.")
    }
}
