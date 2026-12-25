package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ThoroughInvestigation = card("Thorough Investigation") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever you attack, investigate. (Create a Clue token. It's an artifact with \"{2}, Sacrifice " +
        "this token: Draw a card.\")\n" +
        "Whenever you sacrifice a Clue, venture into the dungeon. (Enter the first room or advance to the " +
        "next room.)"

    triggeredAbility {
        trigger = Triggers.you.attacks()
        effect = Effects.Investigate()
    }

    triggeredAbility {
        trigger = Triggers.you.sacrifices(GameObjectFilter.Permanent.withSubtype("Clue"))
        effect = Effects.VentureIntoTheDungeon()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Aaron J. Riley"
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a40e6034-aa05-4542-ac12-78e6a76d86e9.jpg?1783926257"
        ruling("2021-07-23", "Choosing the dungeon or room to venture into is part of resolving the venture into the dungeon keyword action. Once that choice is made, players may not respond until after the appropriate room ability has triggered.")
        ruling("2021-07-23", "You can only move forward (well, downward) in a dungeon, never backwards or sideways.")
        ruling("2021-07-23", "A player may only have one dungeon in the command zone at a time.")
        ruling("2021-07-23", "Dungeons are removed from the game as a state-based action.")
        ruling("2021-07-23", "To venture into the dungeon, a player moves their venture marker into the next room of the dungeon they are currently in. If they aren't currently in a dungeon, that player instead chooses a dungeon card from outside the game, puts it into the command zone, and moves their venture marker onto the first room.")
        ruling("2021-07-23", "Thorough Investigation's first ability can trigger only once per combat, no matter how many creatures you attack with.")
        ruling("2021-07-23", "Moving into a dungeon room will cause its room ability to trigger.")
        ruling("2021-07-23", "Once you resolve the last room ability of a dungeon, that dungeon is now completed and is removed from the game.")
        ruling("2021-07-23", "If you somehow venture into the dungeon while a room's ability is on the stack, you will continue on in the dungeon. If you're already in the last room, complete that dungeon and start a new one.")
        ruling("2021-07-23", "The player venturing into the dungeon chooses which dungeon they will venture into. They may choose a dungeon that they have already completed this game.")
        ruling("2021-07-23", "Dungeon cards are not part of a player's deck or sideboard. In both constructed and limited formats, players can use any dungeon card when they venture into the dungeon.")
    }
}
