package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.chooseFriendsAndFoes
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KhorvathsFury = card("Khorvath's Fury") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "For each player, choose friend or foe. Each friend discards all cards from their hand, then draws that many cards plus one. Khorvath's Fury deals damage to each foe equal to the number of cards in their hand."

    spell {
        effect = Effects.Pipeline {
            val (friends, foes) = chooseFriendsAndFoes()
            val discarded = collectFrom(friends) { gather(Zone.HAND) }
            discard(discarded)
            forEachPlayer(friends) {
                val own = filter(discarded, GameObjectFilter.Any.ownedByYou())
                run(Effects.DrawCards(own.count + 1))
            }
            forEachPlayer(foes) {
                run(Effects.DealDamage(DynamicAmounts.cardsInYourHand(), EffectTarget.Controller))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "59"
        artist = "Mark Behm"
        imageUri = "https://cards.scryfall.io/normal/front/3/9/39107560-58d5-4a7d-84a0-df26f89856b4.jpg?1783934859"
        ruling("2018-06-08", "Players can’t take actions in between the time that friends perform their actions and the time that foes perform theirs. If any abilities trigger from friends performing actions, those triggers won’t be put onto the stack until the foes perform their actions and the spell finishes resolving.")
        ruling("2018-06-08", "If a friend has zero cards in hand, that player discards nothing and draws one card.")
        ruling("2018-06-08", "The designation of friend or foe is only relevant to the spell that asks you to choose. A player you call your friend doesn’t become your teammate, and the next “friend or foe” spell you cast could name that player your foe.")
        ruling("2018-06-08", "You may call a player a friend or a foe even if that player will be instructed to perform an impossible action. For example, for Regna’s Sanction, a foe may control no untapped creatures.")
        ruling("2018-06-08", "Friends perform their specified actions before foes. This means that a friend’s action may cause a triggered ability of a foe’s permanent to trigger before that foe’s action causes that permanent to leave the battlefield.")
        ruling("2018-06-08", "You make this choice for yourself as well as each other player. In some rare cases, you may wish to call yourself (or your teammate in a Two-Headed Giant game) a foe. You can do that.")
    }
}
