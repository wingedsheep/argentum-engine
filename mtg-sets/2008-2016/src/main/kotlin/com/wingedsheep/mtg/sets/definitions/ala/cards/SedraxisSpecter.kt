package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sedraxis Specter
 * {U}{B}{R}
 * Creature — Specter
 * 3/2
 * Flying
 * Whenever this creature deals combat damage to a player, that player discards a card.
 * Unearth {1}{B}
 */
val SedraxisSpecter = card("Sedraxis Specter") {
    manaCost = "{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Creature — Specter"
    power = 3
    toughness = 2
    oracleText = "Flying\n" +
        "Whenever this creature deals combat damage to a player, that player discards a card.\n" +
        "Unearth {1}{B} ({1}{B}: Return this card from your graveyard to the battlefield. It gains haste. " +
        "Exile it at the beginning of the next end step or if it would leave the battlefield. " +
        "Unearth only as a sorcery.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Patterns.Hand.discardCards(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    unearth("{1}{B}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "192"
        artist = "Cole Eastburn"
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c6ca8f2a-ee0e-4708-97d8-c1836d824d4e.jpg"
    }
}
