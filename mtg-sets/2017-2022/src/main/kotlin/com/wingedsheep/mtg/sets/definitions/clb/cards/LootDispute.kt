package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.PlayerDesignation
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.PlayerHasDesignation
import com.wingedsheep.sdk.scripting.references.Player

val LootDispute = card("Loot Dispute") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, you take the initiative and create a Treasure token.\n" +
        "Whenever you attack the player who has the initiative, create a Treasure token.\n" +
        "Loud Ruckus — Whenever you complete a dungeon, create a 5/5 red Dragon creature token with flying."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.TakeTheInitiative() then Effects.CreateTreasure()
    }

    triggeredAbility {
        trigger = Triggers.you.attacksAPlayer()
        triggerRestriction = PlayerHasDesignation(Player.DefendingPlayer, PlayerDesignation.INITIATIVE)
        effect = Effects.CreateTreasure()
    }

    triggeredAbility {
        trigger = Triggers.you.completesADungeon()
        effect = Effects.CreateToken(
            power = 5, toughness = 5, count = 1,
            creatureTypes = setOf("Dragon"),
            colors = setOf(Color.RED),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/c/8/c87386f2-5e90-4efd-a5d7-4716220d6ab7.jpg?1783922311"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "631"
        artist = "Francisco Miyara"
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8a225e62-e95d-4b9b-aab7-25925e35b925.jpg?1783922528"
        ruling("2022-06-10", "Similarly, when instructed to venture into Undercity, you can’t start a dungeon that isn’t Undercity.")
        ruling("2022-06-10", "There is no initiative in a game until an effect instructs a player to take the initiative. Once a player is instructed to do this, they have the initiative until another player takes the initiative.")
        ruling("2022-06-10", "If the player with the initiative leaves the game, the active player takes the initiative at the same time that player leaves the game. If the active player is leaving the game or if there is no active player, the next player in turn order takes the initiative.")
        ruling("2022-06-10", "In a Two-Headed Giant game, if both players on a team deal combat damage to the player that has the initiative at the same time, the player with the initiative will choose the order of the triggered abilities. Then, as those abilities resolve, one team member takes the initiative (and ventures into Undercity) and then the other team member does the same. The last player to take the initiative keeps it until the initiative changes again.")
        ruling("2022-06-10", "A player who currently has the initiative may take the initiative again. This causes that player to venture into Undercity again, but does not cause them to have multiple initiative designations.")
        ruling("2022-06-10", "Only one player can have the initiative at a time. As one player takes the initiative, any other player that had the initiative ceases to have it.")
        ruling("2022-06-10", "If you aren’t in a dungeon when instructed to venture into Undercity, you will put Undercity into the command zone and move your venture marker to Secret Entrance (the first room).")
        ruling("2022-06-10", "If you’re already in a dungeon when instructed to venture into Undercity, you move to the next room of that dungeon. If you are already in the last room, you will complete that dungeon and start Undercity. This is true whether you’re already in Undercity or any other dungeon.")
        ruling("2022-06-10", "You cannot venture into Undercity unless instructed to do so, either because you have the initiative at the beginning of your upkeep or because you take the initiative. Notably, if you aren’t in a dungeon and an effect instructs you to venture into the dungeon (not venture into Undercity), you can’t start Undercity.")
        ruling("2022-06-10", "The initiative is a designation a player can have. A player with the initiative designation is said to “have the initiative.” The initiative carries two inherent rules. First, whenever a player takes the initiative, and at the beginning of the upkeep of the player with the initiative, that player ventures into Undercity. Second, whenever one or more creatures a player controls deal combat damage to the player who has the initiative, the first player takes the initiative. Also, some abilities will refer to having the initiative and provide other benefits.")
    }
}
