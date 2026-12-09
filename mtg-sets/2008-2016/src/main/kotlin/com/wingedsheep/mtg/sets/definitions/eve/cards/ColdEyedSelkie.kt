package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Cold-Eyed Selkie (EVE #149)
 * {1}{G/U}{G/U}
 * Creature — Merfolk Rogue
 * 1/1
 * Islandwalk
 * Whenever this creature deals combat damage to a player, you may draw that many cards.
 */
val ColdEyedSelkie = card("Cold-Eyed Selkie") {
    manaCost = "{1}{G/U}{G/U}"
    typeLine = "Creature — Merfolk Rogue"
    power = 1
    toughness = 1
    oracleText = "Islandwalk (This creature can't be blocked as long as defending player controls an Island.)\n" +
        "Whenever this creature deals combat damage to a player, you may draw that many cards."

    keywords(Keyword.ISLANDWALK)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.May(
            Effects.DrawCards(DynamicAmounts.triggerDamageAmount())
        )
        description = "Whenever this creature deals combat damage to a player, you may draw that many cards."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "149"
        artist = "Jaime Jones"
        imageUri = "https://cards.scryfall.io/normal/front/3/8/38b266c6-20f9-46ae-990d-0017144971e7.jpg?1783942662"
    }
}
