package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Conspiracy
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val SovereignsRealm = card("Sovereign's Realm") {
    colorIdentity = ""
    typeLine = "Conspiracy"
    oracleText = "(Start the game with this conspiracy face up in the command zone.)\n" +
        "Your starting deck can't have basic land cards and your starting hand size is five.\n" +
        "Exile a card from your hand: This turn, you may play basic lands from outside the game.\n" +
        "Basic lands you control have \"{T}: Add one mana of any color.\""

    conspiracy = Conspiracy(startingHand = 5, excludesBasics = true)

    activatedAbility {
        activateFromZone = Zone.COMMAND
        cost = Costs.ExileFromHand()
        effect = Effects.Pipeline {
            val basics = gather(Zone.SIDEBOARD, Player.You, GameObjectFilter.BasicLand)
            run(Effects.GrantMayPlayFromExile(basics, MayPlayExpiry.EndOfTurn))
        }
    }

    staticAbility {
        ability = GrantActivatedAbility(grantedActivatedAbility {
            cost = Costs.Tap
            effect = Effects.AddAnyColorMana()
            manaAbility = true
            timing = TimingRule.ManaAbility
        }, GroupFilter(GameObjectFilter.BasicLand.youControl()))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "10"
        artist = "Daniel Ljunggren"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/abefb30c-780d-4496-8fc6-6e1b80686c15.jpg?1783937371"
        ruling("2016-08-23", "Conspiracies are colorless, have no mana cost, and can't be cast as spells.")
        ruling("2016-08-23", "Conspiracies are never put into your deck. Instead, you put any number of conspiracies from your card pool into the command zone as the game begins. These conspiracies are face up unless they have hidden agenda, in which case they begin the game face down.")
        ruling("2016-08-23", "In Limited and Constructed events, \"outside the game\" means your sideboard. In Limited events, your sideboard is considered to have as many cards named Plains, Island, Swamp, Mountain, and Forest as needed. You don't have to draft such cards.")
        ruling("2016-08-23", "You can never play lands on another player's turn. Activating the ability of Sovereign's Realm during an opponent's turn won't allow you to play lands that turn.")
        ruling("2016-08-23", "Even though your starting hand size is five, nothing else about the pregame procedure changes.")
        ruling("2016-08-23", "A conspiracy doesn't count as a card in your deck for purposes of meeting minimum deck size requirements. (In most drafts, the minimum deck size is 40 cards.)")
        ruling("2016-08-23", "If you're drafting with other sets and draft basic land cards other than the five mentioned above (including Wastes and the \"Snow-Covered\" versions of the typical basic lands), those cards will be in your sideboard and the activated ability of Sovereign's Realm will allow you to play them. Also, invite me to your next draft—your group sounds rad.")
        ruling("2016-08-23", "You can look at any player's face-up conspiracies at any time. You'll also know how many face-down conspiracies a player has in the command zone, although you won't know what they are.")
        ruling("2016-08-23", "Unless an effect states otherwise, you are still limited to one land play on each of your turns. Activating the ability of Sovereign's Realm multiple times on your turn has no additional benefit.")
        ruling("2016-08-23", "You don't have to play with any conspiracy you draft. However, you have only one opportunity to put conspiracies into the command zone, as the game begins. You can't put conspiracies into the command zone after this point.")
        ruling("2016-08-23", "Conspiracies aren't legal for any sanctioned Constructed format, but may be included in other Limited formats, such as Cube Draft.")
        ruling("2016-08-23", "A conspiracy's static and triggered abilities function as long as that conspiracy is face-up in the command zone.")
        ruling("2016-08-23", "The ability of Sovereign's Realm doesn't change when you can play lands. You can still only play them during your main phase, if the stack is empty, if you have priority, and if you have an available land play.")
    }
}
