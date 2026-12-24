package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val PortRazer = card("Port Razer") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Orc Pirate"
    power = 4
    toughness = 4
    oracleText = "Whenever this creature deals combat damage to a player, untap each creature you control. After " +
        "this phase, there is an additional combat phase.\n" +
        "This creature can't attack a player it has already attacked this turn."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Patterns.Group.untapGroup(GroupFilter.AllCreaturesYouControl) then Effects.AddCombatPhase
    }

    staticAbility {
        ability = CantAttackUnless(
            condition = Conditions.Not(Conditions.SourceAttackedPlayerThisTurn(Player.DefendingPlayer)),
            coversPlaneswalkers = false,
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "193"
        artist = "Craig J Spearing"
        flavorText = "\"Smash and grab, loot and burn, then it is the next town's turn!\""
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e0d0527b-bb28-4986-9843-040d06bd9def.jpg?1783928808"
        ruling("2020-11-10", "Port Razer doesn't have to attack in any additional combat it creates (or any other time for that matter).")
        ruling("2024-04-12", "Port Razer's last ability doesn't stop it from attacking a planeswalker or battle during any combat.")
    }
}
