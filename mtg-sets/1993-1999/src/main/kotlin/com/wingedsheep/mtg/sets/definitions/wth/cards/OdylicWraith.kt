package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OdylicWraith = card("Odylic Wraith") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Wraith"
    power = 2
    toughness = 2
    oracleText = "Swampwalk (This creature can't be blocked as long as defending player controls a Swamp.)\n" +
        "Whenever this creature deals damage to a player, that player discards a card."

    keywords(Keyword.SWAMPWALK)

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.AnyPlayer)
        effect = Effects.Discard(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "77"
        artist = "Ian Miller"
        flavorText = "By the time you've seen it, you won't remember that you did."
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a3b7cd1-051c-43a8-b5f0-72a9d704efbc.jpg?1783946733"
        ruling("2008-04-01", "Odylic Wraith’s ability triggers when it deals any kind of damage to a player, not just when it deals combat damage.")
    }
}
