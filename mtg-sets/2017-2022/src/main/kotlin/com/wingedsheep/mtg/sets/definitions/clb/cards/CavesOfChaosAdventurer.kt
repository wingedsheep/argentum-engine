package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val CavesOfChaosAdventurer = card("Caves of Chaos Adventurer") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Barbarian"
    power = 5
    toughness = 3
    oracleText = "Trample\n" +
        "When this creature enters, you take the initiative.\n" +
        "Whenever this creature attacks, exile the top card of your library. If you've completed a " +
        "dungeon, you may play that card this turn without paying its mana cost. Otherwise, you may play " +
        "that card this turn."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.TakeTheInitiative()
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val card = moveTracked(gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(1), Player.You)), CardDestination.ToZone(Zone.EXILE))
            run(Effects.If(Conditions.YouCompletedADungeon, Effects.GrantPlayWithoutPayingCost(card), Effects.GrantMayPlayFromExile(card)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "167"
        artist = "Marcela Medeiros"
        imageUri = "https://cards.scryfall.io/normal/front/0/9/09abb6df-2aa1-4999-b550-db2892faa8c7.jpg?1783922743"
        ruling("2022-06-10", "There is no initiative in a game until an effect instructs a player to take the initiative. Once a player is instructed to do this, they have the initiative until another player takes the initiative.")
        ruling("2022-06-10", "If you have completed a dungeon when Caves of Chaos Adventurer's last ability resolves, you can only play the exiled card without paying its mana cost. You can't choose to play it normally.")
        ruling("2022-06-10", "If you’re already in a dungeon when instructed to venture into Undercity, you move to the next room of that dungeon. If you are already in the last room, you will complete that dungeon and start Undercity. This is true whether you’re already in Undercity or any other dungeon.")
        ruling("2022-06-10", "Only one player can have the initiative at a time. As one player takes the initiative, any other player that had the initiative ceases to have it.")
        ruling("2022-06-10", "The initiative is a designation a player can have. A player with the initiative designation is said to “have the initiative.” The initiative carries two inherent rules. First, whenever a player takes the initiative, and at the beginning of the upkeep of the player with the initiative, that player ventures into Undercity. Second, whenever one or more creatures a player controls deal combat damage to the player who has the initiative, the first player takes the initiative. Also, some abilities will refer to having the initiative and provide other benefits.")
        ruling("2022-06-10", "Caves of Chaos Adventurer's last ability checks to see if you've completed a dungeon at the time you exile a card. If you haven't completed a dungeon at that time, you can't cast it without paying its mana cost, even if you complete a dungeon later during the same turn.")
        ruling("2022-06-10", "If you aren’t in a dungeon when instructed to venture into Undercity, you will put Undercity into the command zone and move your venture marker to Secret Entrance (the first room).")
        ruling("2022-06-10", "In a Two-Headed Giant game, if both players on a team deal combat damage to the player that has the initiative at the same time, the player with the initiative will choose the order of the triggered abilities. Then, as those abilities resolve, one team member takes the initiative (and ventures into Undercity) and then the other team member does the same. The last player to take the initiative keeps it until the initiative changes again.")
        ruling("2022-06-10", "Similarly, when instructed to venture into Undercity, you can’t start a dungeon that isn’t Undercity.")
        ruling("2022-06-10", "A player who currently has the initiative may take the initiative again. This causes that player to venture into Undercity again, but does not cause them to have multiple initiative designations.")
        ruling("2022-06-10", "You cannot venture into Undercity unless instructed to do so, either because you have the initiative at the beginning of your upkeep or because you take the initiative. Notably, if you aren’t in a dungeon and an effect instructs you to venture into the dungeon (not venture into Undercity), you can’t start Undercity.")
        ruling("2022-06-10", "If the player with the initiative leaves the game, the active player takes the initiative at the same time that player leaves the game. If the active player is leaving the game or if there is no active player, the next player in turn order takes the initiative.")
    }
}
