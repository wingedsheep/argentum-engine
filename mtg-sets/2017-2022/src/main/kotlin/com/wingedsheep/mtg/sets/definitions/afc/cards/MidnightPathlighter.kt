package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val MidnightPathlighter = card("Midnight Pathlighter") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 3
    oracleText = "Creatures you control can't be blocked except by legendary creatures.\n" +
        "Whenever one or more creatures you control deal combat damage to a player, venture into the " +
        "dungeon. (Enter the first room or advance to the next room.)"

    staticAbility {
        ability = CantBeBlockedExceptBy(GameObjectFilter.Creature.legendary(), GroupFilter.AllCreaturesYouControl)
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature).dealCombatDamageToAPlayer()
        effect = Effects.VentureIntoTheDungeon()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "52"
        artist = "PINDURSKI"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8eb6f699-1b5d-412b-a697-ee94b7be07a6.jpg?1783926238"
        ruling("2021-07-23", "Choosing the dungeon or room to venture into is part of resolving the venture into the dungeon keyword action. Once that choice is made, players may not respond until after the appropriate room ability has triggered.")
        ruling("2021-07-23", "Dungeons are removed from the game as a state-based action.")
        ruling("2021-07-23", "If you somehow venture into the dungeon while a room's ability is on the stack, you will continue on in the dungeon. If you're already in the last room, complete that dungeon and start a new one.")
        ruling("2021-07-23", "Dungeon cards are not part of a player's deck or sideboard. In both constructed and limited formats, players can use any dungeon card when they venture into the dungeon.")
        ruling("2021-07-23", "Moving into a dungeon room will cause its room ability to trigger.")
        ruling("2021-07-23", "A player may only have one dungeon in the command zone at a time.")
        ruling("2021-07-23", "Unblocked creatures with double strike deal damage twice, which will cause Midnight Pathlighter's last ability to trigger twice.")
        ruling("2021-07-23", "You can only move forward (well, downward) in a dungeon, never backwards or sideways.")
        ruling("2021-07-23", "The player venturing into the dungeon chooses which dungeon they will venture into. They may choose a dungeon that they have already completed this game.")
        ruling("2021-07-23", "To venture into the dungeon, a player moves their venture marker into the next room of the dungeon they are currently in. If they aren't currently in a dungeon, that player instead chooses a dungeon card from outside the game, puts it into the command zone, and moves their venture marker onto the first room.")
        ruling("2021-07-23", "Once you resolve the last room ability of a dungeon, that dungeon is now completed and is removed from the game.")
    }
}
