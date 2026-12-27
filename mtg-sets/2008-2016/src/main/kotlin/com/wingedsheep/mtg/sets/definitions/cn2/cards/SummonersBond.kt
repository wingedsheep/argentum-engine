package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Conspiracy
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val SummonersBond = card("Summoner's Bond") {
    colorIdentity = ""
    typeLine = "Conspiracy"
    oracleText = "Double agenda (Start the game with this conspiracy face down in the command zone and secretly choose two different card names. You may turn this conspiracy face up any time and reveal those names.)\n" +
        "Whenever you cast a creature spell with one of the chosen names, you may search your library for a creature card with the other chosen name, reveal it, put it into your hand, then shuffle."

    conspiracy = Conspiracy(hiddenNames = 2)

    triggeredAbility {
        triggerZones = setOf(Zone.COMMAND)
        trigger = Triggers.you.casts(GameObjectFilter.Creature.namedFromChosenComponent(ChoiceSlot.CARD_NAME))
        effect = Effects.May(Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Creature.namedFromChosenComponent(ChoiceSlot.SECOND_CARD_NAME),
            count = 1, destination = SearchDestination.HAND, reveal = true, shuffleAfter = true
        ))
    }

    triggeredAbility {
        triggerZones = setOf(Zone.COMMAND)
        trigger = Triggers.you.casts(GameObjectFilter.Creature.namedFromChosenComponent(ChoiceSlot.SECOND_CARD_NAME))
        effect = Effects.May(Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Creature.namedFromChosenComponent(ChoiceSlot.CARD_NAME),
            count = 1, destination = SearchDestination.HAND, reveal = true, shuffleAfter = true
        ))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "11"
        artist = "Jesper Ejsing"
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c4f16145-1ace-48a9-bd98-b0aea3e4bf62.jpg?1783937368"
        ruling("2016-08-23", "A conspiracy doesn't count as a card in your deck for purposes of meeting minimum deck size requirements. (In most drafts, the minimum deck size is 40 cards.)")
        ruling("2016-08-23", "Conspiracies aren't legal for any sanctioned Constructed format, but may be included in other Limited formats, such as Cube Draft.")
        ruling("2016-08-23", "As a special action, you may turn a face-down conspiracy face up. You may do so any time you have priority. This action doesn't use the stack and can't be responded to. Once face up, the named card is revealed and the conspiracy's abilities will affect the game.")
        ruling("2016-08-23", "At the end of the game, you must reveal any face-down conspiracies you own in the command zone to all players.")
        ruling("2016-08-23", "You don't have to play with any conspiracy you draft. However, you have only one opportunity to put conspiracies into the command zone, as the game begins. You can't put conspiracies into the command zone after this point.")
        ruling("2016-08-23", "If you play multiple games after the draft, you can name a different card in each new game.")
        ruling("2016-08-23", "You must name a Magic card. Notably, you can't name a token.")
        ruling("2016-08-23", "Conspiracies are colorless, have no mana cost, and can't be cast as spells.")
        ruling("2016-08-23", "A conspiracy with hidden agenda that has a triggered ability must be face up before that ability's trigger condition is met in order for it to trigger. Turning it face up afterward won't have any effect.")
        ruling("2016-08-23", "You can look at any player's face-up conspiracies at any time. You'll also know how many face-down conspiracies a player has in the command zone, although you won't know what they are.")
        ruling("2016-08-23", "There are several ways to secretly name a card, including writing the name on a piece of paper that's kept with the face-down conspiracy. If you have multiple face-down conspiracies, you may name a different card for each one. It's important that each named card is clearly associated with only one of the conspiracies.")
        ruling("2016-08-23", "Double agenda is a variant of hidden agenda. The only difference is you secretly name two different cards instead of one.")
        ruling("2016-08-23", "You name the card as the game begins, as you put the conspiracy into the command zone, not as you turn the face-down conspiracy face up.")
        ruling("2016-08-23", "The last ability of Summoner's Bond will resolve before the creature spell that caused it to trigger.")
        ruling("2016-08-23", "A conspiracy's static and triggered abilities function as long as that conspiracy is face-up in the command zone.")
        ruling("2016-08-23", "At the end of the game, you must reveal any face-down conspiracies you own in the command zone to all players. Notably, you can't bluff conspiracies with hidden agenda by putting other cards into the command zone face down as the game starts.")
        ruling("2016-08-23", "Conspiracies are never put into your deck. Instead, you put any number of conspiracies from your card pool into the command zone as the game begins. These conspiracies are face up unless they have hidden agenda, in which case they begin the game face down.")
    }
}
