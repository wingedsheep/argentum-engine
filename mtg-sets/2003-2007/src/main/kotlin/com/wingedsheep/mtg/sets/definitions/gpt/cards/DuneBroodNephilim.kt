package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

val DuneBroodNephilim = card("Dune-Brood Nephilim") {
    manaCost = "{B}{R}{G}{W}"
    colorIdentity = "WBRG"
    typeLine = "Creature — Nephilim"
    power = 3
    toughness = 3
    oracleText = "Whenever this creature deals combat damage to a player, create a 1/1 colorless Sand creature token for each land you control."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.CreateToken(
            count = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land).count(),
            power = 1,
            toughness = 1,
            creatureTypes = setOf("Sand"),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "110"
        artist = "Jim Murray"
        flavorText = "When it awoke, it spawned nameless thousands to herald its arrival."
        imageUri = "https://cards.scryfall.io/normal/front/1/5/15b4ee44-28c4-4a39-9c06-aca43787954f.jpg"
    }
}
