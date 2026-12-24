package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SefrisOfTheHiddenWays = card("Sefris of the Hidden Ways") {
    manaCost = "{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Human Wizard"
    power = 2
    toughness = 3
    oracleText = "Whenever one or more creature cards are put into your graveyard from anywhere, venture into the " +
        "dungeon. This ability triggers only once each turn. (To venture into the dungeon, enter the first " +
        "room or advance to the next room.)\n" +
        "Create Undead — Whenever you complete a dungeon, return target creature card from your graveyard " +
        "to the battlefield."

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature).putIntoYourGraveyard()
        oncePerTurn = true
        effect = Effects.VentureIntoTheDungeon()
    }

    triggeredAbility {
        trigger = Triggers.you.completesADungeon()
        val t = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.PutOntoBattlefieldFromGraveyard(t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "3"
        artist = "Ryan Pancoast"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d30255f6-e058-476a-b377-2ee4c9178ed1.jpg?1783926260"
        ruling("2021-07-23", "Moving into a dungeon room will cause its room ability to trigger.")
        ruling("2021-07-23", "To venture into the dungeon, a player moves their venture marker into the next room of the dungeon they are currently in. If they aren't currently in a dungeon, that player instead chooses a dungeon card from outside the game, puts it into the command zone, and moves their venture marker onto the first room.")
        ruling("2021-07-23", "Choosing the dungeon or room to venture into is part of resolving the venture into the dungeon keyword action. Once that choice is made, players may not respond until after the appropriate room ability has triggered.")
        ruling("2021-07-23", "Dungeon cards are not part of a player's deck or sideboard. In both constructed and limited formats, players can use any dungeon card when they venture into the dungeon.")
        ruling("2021-07-23", "You can only move forward (well, downward) in a dungeon, never backwards or sideways.")
        ruling("2021-07-23", "If you somehow venture into the dungeon while a room's ability is on the stack, you will continue on in the dungeon. If you're already in the last room, complete that dungeon and start a new one.")
        ruling("2021-07-23", "A player may only have one dungeon in the command zone at a time.")
        ruling("2021-07-23", "The player venturing into the dungeon chooses which dungeon they will venture into. They may choose a dungeon that they have already completed this game.")
        ruling("2021-07-23", "Dungeons are removed from the game as a state-based action.")
        ruling("2021-07-23", "Sefris of the Hidden Ways' first ability looks only at the type the card has in the graveyard, not the type it had in any other zone. For example, animated lands dying won't cause the ability to trigger. The opposite is also true. For example, if a creature that was cast as an Adventure is countered, it's a creature card in the graveyard and the first ability will trigger.")
        ruling("2021-07-23", "Once you resolve the last room ability of a dungeon, that dungeon is now completed and is removed from the game.")
        ruling("2021-09-24", "Sefris of the Hidden Ways must be on the battlefield for its first ability to trigger. It does not trigger when Sefris goes to the graveyard from the battlefield, even if other creature cards also went to the graveyard at the same time.")
    }
}
