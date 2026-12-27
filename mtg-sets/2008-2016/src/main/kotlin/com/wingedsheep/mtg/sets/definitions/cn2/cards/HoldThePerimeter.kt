package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Conspiracy
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HoldThePerimeter = card("Hold the Perimeter") {
    colorIdentity = ""
    typeLine = "Conspiracy"
    oracleText = "(Start the game with this conspiracy face up in the command zone.)\n" +
        "At the beginning of your first upkeep, create a 1/2 white Soldier creature token with defender.\n" +
        "At the beginning of each other player's first upkeep, that player creates a 1/1 red Goblin creature token with \"This token can't block.\""

    conspiracy = Conspiracy()

    triggeredAbility {
        triggerZones = setOf(Zone.COMMAND)
        trigger = Triggers.you.beginningOfFirstUpkeep()
        effect = Effects.CreateToken(1, 2, setOf(Color.WHITE), setOf("Soldier"), setOf(Keyword.DEFENDER))
    }

    triggeredAbility {
        triggerZones = setOf(Zone.COMMAND)
        trigger = Triggers.player(Player.EachOtherPlayer).beginningOfFirstUpkeep()
        effect = Effects.CreateToken(1, 1, setOf(Color.RED), setOf("Goblin"),
            controller = EffectTarget.PlayerRef(Player.ActivePlayer), staticAbilities = listOf(CantBlock()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Jason A. Engle"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/00717f7c-0778-4a02-b6c0-b3c3f07e75a9.jpg?1783937368"
        ruling("2016-08-23", "You don't have to play with any conspiracy you draft. However, you have only one opportunity to put conspiracies into the command zone, as the game begins. You can't put conspiracies into the command zone after this point.")
        ruling("2016-08-23", "A conspiracy doesn't count as a card in your deck for purposes of meeting minimum deck size requirements. (In most drafts, the minimum deck size is 40 cards.)")
        ruling("2016-08-23", "Conspiracies are colorless, have no mana cost, and can't be cast as spells.")
        ruling("2016-08-23", "Conspiracies are never put into your deck. Instead, you put any number of conspiracies from your card pool into the command zone as the game begins. These conspiracies are face up unless they have hidden agenda, in which case they begin the game face down.")
        ruling("2016-08-23", "The Goblin tokens can't attack the turn they are put onto the battlefield.")
        ruling("2016-08-23", "Conspiracies aren't legal for any sanctioned Constructed format, but may be included in other Limited formats, such as Cube Draft.")
        ruling("2016-08-23", "You can look at any player's face-up conspiracies at any time. You'll also know how many face-down conspiracies a player has in the command zone, although you won't know what they are.")
        ruling("2016-08-23", "A conspiracy's static and triggered abilities function as long as that conspiracy is face-up in the command zone.")
    }
}
