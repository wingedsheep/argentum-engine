package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val CurseOfUnbinding = card("Curse of Unbinding") {
    manaCost = "{6}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura Curse"
    oracleText = "Enchant player\n" +
        "At the beginning of enchanted player's upkeep, that player reveals cards from the top of their " +
        "library until they reveal a creature card. Put that card onto the battlefield under your control. " +
        "That player puts the rest of the revealed cards into their graveyard."

    auraTarget = Targets.Player

    triggeredAbility {
        trigger = Triggers.player(Player.EnchantedPlayer).beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val (found, revealed) = gatherUntilMatch(GameObjectFilter.Creature, Player.ActivePlayer)
            reveal(revealed)
            val rest = exclude(revealed, found)
            move(found, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            toGraveyard(rest, Player.ActivePlayer)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Sebastian Giacobino"
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b56ccbc-efc7-4c5c-84be-b63f8c4cd63c.jpg?1783925380"
        ruling("2021-09-24", "The controller of Curse of Unbinding puts the creature card onto the battlefield under their control. This may not be the same player as the enchanted player.")
    }
}
