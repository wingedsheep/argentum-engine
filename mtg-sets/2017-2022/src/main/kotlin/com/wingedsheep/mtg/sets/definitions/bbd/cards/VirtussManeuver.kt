package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.chooseFriendsAndFoes
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val VirtussManeuver = card("Virtus's Maneuver") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "For each player, choose friend or foe. Each friend returns a creature card from their graveyard to their hand. Each foe sacrifices a creature of their choice."

    spell {
        effect = Effects.Pipeline {
            val (friends, foes) = chooseFriendsAndFoes()
            toHand(collectFrom(friends) {
                val cards = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Creature)
                chooseExactly(1, cards, prompt = "Choose a creature card to return to hand")
            })
            sacrifice(collectFrom(foes) {
                val choices = gather(CardSource.ControlledPermanents(Player.You, GameObjectFilter.Creature, forSacrifice = true))
                chooseExactly(1, choices, prompt = "Choose a creature to sacrifice", useTargetingUI = true)
            })
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "54"
        artist = "Tomasz Jedruszek"
        flavorText = "Brutality had never been so exquisite."
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73f2e058-c1a8-4a66-b1da-1b3885c6736f.jpg?1783934859"
        ruling("2018-06-08", "You make this choice for yourself as well as each other player. In some rare cases, you may wish to call yourself (or your teammate in a Two-Headed Giant game) a foe. You can do that.")
        ruling("2018-06-08", "Friends perform their specified actions before foes. This means that a friend’s action may cause a triggered ability of a foe’s permanent to trigger before that foe’s action causes that permanent to leave the battlefield.")
        ruling("2018-06-08", "When Virtus’s Maneuver resolves and you choose friend or foe, first the next friend in turn order (or, if it’s a friend’s turn, that friend) chooses a creature card in their graveyard, then each other friend in turn order does the same, then each of those players return those cards to their hands at the same time. Friends will know choices made by earlier players when making their choices. Repeat this process for foes, who choose a creature one at a time and then sacrifice them all at the same time.")
        ruling("2018-06-08", "The designation of friend or foe is only relevant to the spell that asks you to choose. A player you call your friend doesn’t become your teammate, and the next “friend or foe” spell you cast could name that player your foe.")
        ruling("2018-06-08", "Players can’t take actions in between the time that friends perform their actions and the time that foes perform theirs. If any abilities trigger from friends performing actions, those triggers won’t be put onto the stack until the foes perform their actions and the spell finishes resolving.")
        ruling("2018-06-08", "You may call a player a friend or a foe even if that player will be instructed to perform an impossible action. For example, for Regna’s Sanction, a foe may control no untapped creatures.")
    }
}
