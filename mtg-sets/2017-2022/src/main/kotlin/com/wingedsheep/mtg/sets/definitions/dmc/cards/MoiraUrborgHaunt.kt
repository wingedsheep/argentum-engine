package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MoiraUrborgHaunt = card("Moira, Urborg Haunt") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Spirit Wizard"
    power = 3
    toughness = 2
    oracleText = "Menace\n" +
        "Whenever Moira deals combat damage to a player, return to the battlefield target creature card in " +
        "your graveyard that was put there from the battlefield this turn."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val t = target(TargetFilter(GameObjectFilter.Creature.ownedByYou().putIntoGraveyardFromBattlefieldThisTurn(), zone = Zone.GRAVEYARD))
        effect = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Marta Nael"
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0a5c9d99-8fbc-4a74-99a5-32ba71eb2b62.jpg?1783921478"
        ruling("2022-09-09", "You may target a creature card with Moira's triggered ability that was put into your graveyard as a result of combat damage dealt in the same combat damage step.")
    }
}
