package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SkipStepOrPhase
import com.wingedsheep.sdk.scripting.references.Player

val PsychicPossession = card("Psychic Possession") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant opponent\n" +
        "Skip your draw step.\n" +
        "Whenever enchanted opponent draws a card, you may draw a card."

    auraTarget = Targets.Opponent

    staticAbility {
        ability = SkipStepOrPhase(TurnPart.DRAW_STEP)
    }

    triggeredAbility {
        trigger = Triggers.player(Player.EnchantedPlayer).draws()
        effect = Effects.May(Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Mark Tedin"
        flavorText = "\"You will do the thinking for the both of us!\""
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e8364ce0-4c11-4af0-9f4b-e4c20d640dfc.jpg?1783943437"
        ruling("2006-05-01", "An Aura with enchant opponent can't be attached to a permanent.")
        ruling("2006-05-01", "Enchanting an opponent works very much like enchanting a permanent. The Aura spell targets the opponent. When it resolves, it enters \"attached\" to that player. Once it's on the battlefield, it no longer targets that player.")
        ruling("2006-05-01", "Psychic Possession's controller, not the enchanted player, skips their draw step.")
        ruling("2006-05-01", "If Psychic Possession's controller ever happens to be the player it's enchanting, Psychic Possession will be put into its owner's graveyard as a state-based action.")
        ruling("2006-05-01", "In a multiplayer game, if the enchanted opponent leaves the game, Psychic Possession will be put into its owner's graveyard as a state-based action. If Psychic Possession's owner leaves the game, Psychic Possession immediately leaves the game; this is not a state-based action.")
    }
}
