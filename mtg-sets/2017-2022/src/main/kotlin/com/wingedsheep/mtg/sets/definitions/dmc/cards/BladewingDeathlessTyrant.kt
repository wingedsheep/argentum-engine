package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

val BladewingDeathlessTyrant = card("Bladewing, Deathless Tyrant") {
    manaCost = "{5}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Dragon Skeleton"
    power = 6
    toughness = 6
    oracleText = "Flying, haste\n" +
        "Whenever Bladewing deals combat damage to a player or planeswalker, for each creature card in " +
        "your graveyard, create a 2/2 black Zombie Knight creature token with menace."

    keywords(Keyword.FLYING, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayerOrPlaneswalker)
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.Creature),
            creatureTypes = setOf("Zombie", "Knight"),
            colors = setOf(Color.BLACK),
            keywords = setOf(Keyword.MENACE),
            imageUri = "https://cards.scryfall.io/normal/front/1/4/145bd35c-efcb-4aee-8f13-349961979046.jpg?1783921136"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Antonio José Manzanedo"
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7dcf3b3e-e986-4add-a3c6-4e92a6f72a12.jpg?1783921475"
        ruling("2022-09-09", "The number of creature cards in your graveyard is determined at the time the triggered ability resolves. If any creature cards are in your graveyard as a result of dying in the same combat damage step that the ability triggered in, they will be counted.")
    }
}
