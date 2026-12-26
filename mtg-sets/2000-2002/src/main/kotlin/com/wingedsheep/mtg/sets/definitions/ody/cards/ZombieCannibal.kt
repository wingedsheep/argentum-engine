package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ZombieCannibal = card("Zombie Cannibal") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature deals combat damage to a player, you may exile target card from that " +
        "player's graveyard."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val t = target(TargetFilter.CardInGraveyard.ownedByTriggeringPlayer())
        effect = Effects.May(Effects.Move(t, Zone.EXILE))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "169"
        artist = "Adam Rex"
        flavorText = "Nothing is sacred to the undead—not even their own kind."
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5fe73ea4-caa2-41de-a065-272a4d850362.jpg?1783945238"
    }
}
