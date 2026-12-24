package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val RadiantSolar = card("Radiant Solar") {
    manaCost = "{5}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    power = 3
    toughness = 6
    oracleText = "Flying, lifelink\n" +
        "Whenever this creature or another nontoken creature you control enters, venture into the dungeon. " +
        "(Enter the first room or advance to the next room.)\n" +
        "{W}, Discard this card: Venture into the dungeon and you gain 3 life."

    keywords(Keyword.FLYING, Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.VentureIntoTheDungeon()
    }

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.nontoken().youControl()).enters()
        effect = Effects.VentureIntoTheDungeon()
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.DiscardSelf)
        effect = Effects.VentureIntoTheDungeon() then Effects.GainLife(3)
        activateFromZone = Zone.HAND
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Alexander Mokhov"
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fa0e443a-c479-40ab-9702-8beca3e5ab95.jpg?1783926257"
        ruling("2021-07-23", "Choosing the dungeon or room to venture into is part of resolving the venture into the dungeon keyword action. Once that choice is made, players may not respond until after the appropriate room ability has triggered.")
        ruling("2021-07-23", "You can only move forward (well, downward) in a dungeon, never backwards or sideways.")
        ruling("2021-07-23", "Dungeon cards are not part of a player's deck or sideboard. In both constructed and limited formats, players can use any dungeon card when they venture into the dungeon.")
        ruling("2021-07-23", "Once you resolve the last room ability of a dungeon, that dungeon is now completed and is removed from the game.")
        ruling("2021-07-23", "To venture into the dungeon, a player moves their venture marker into the next room of the dungeon they are currently in. If they aren't currently in a dungeon, that player instead chooses a dungeon card from outside the game, puts it into the command zone, and moves their venture marker onto the first room.")
        ruling("2021-07-23", "Dungeons are removed from the game as a state-based action.")
        ruling("2021-07-23", "The player venturing into the dungeon chooses which dungeon they will venture into. They may choose a dungeon that they have already completed this game.")
        ruling("2021-07-23", "If you somehow venture into the dungeon while a room's ability is on the stack, you will continue on in the dungeon. If you're already in the last room, complete that dungeon and start a new one.")
        ruling("2021-07-23", "A player may only have one dungeon in the command zone at a time.")
        ruling("2021-07-23", "A token copy of Radiant Solar entering the battlefield will cause its own ability to trigger, but not that of any other Radiant Solars.")
        ruling("2021-07-23", "Moving into a dungeon room will cause its room ability to trigger.")
    }
}
