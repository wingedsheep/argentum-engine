package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AbyssalSpecter = card("Abyssal Specter") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Specter"
    power = 2
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever this creature deals damage to a player, that player discards a card."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.AnyPlayer)
        effect = Patterns.Hand.discardCards(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "113"
        artist = "Ruth Thompson"
        flavorText = "\"Open the gates, and bid them enter.\"\n—Lim-Dûl, the Necromancer"
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fc26f19c-bcf7-4bd8-af42-4757dbe47fb1.jpg?1783947505"
    }
}
