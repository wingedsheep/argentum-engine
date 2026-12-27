package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.chooseFriendsAndFoes
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RegnasSanction = card("Regna's Sanction") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "For each player, choose friend or foe. Each friend puts a +1/+1 counter on each creature they control. Each foe chooses one untapped creature they control, then taps the rest."

    spell {
        effect = Effects.Pipeline {
            val (friends, foes) = chooseFriendsAndFoes()
            forEachPlayer(friends) {
                run(Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl, Effects.AddCounters(
                    CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity
                )))
            }
            val toTap = collectFrom(foes) {
                val untapped = gather(GameObjectFilter.Creature.untapped().youControl())
                val (_, rest) = chooseExactlySplit(1, untapped, prompt = "Choose a creature to leave untapped", useTargetingUI = true)
                rest
            }
            // Each foe taps their own creatures, so "whenever you tap" abilities see the right player.
            forEachPlayer(foes) {
                run(Effects.TapCollection(filter(toTap, GameObjectFilter.Creature.youControl())))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Bayard Wu"
        flavorText = "\"Show them the light, my love.\"\n—Krav, the Unredeemed"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3ea0c6c5-f782-40bf-a0c9-ee7e97963146.jpg?1783934869"
        ruling("2018-06-08", "The designation of friend or foe is only relevant to the spell that asks you to choose. A player you call your friend doesn’t become your teammate, and the next “friend or foe” spell you cast could name that player your foe.")
        ruling("2018-06-08", "When Regna’s Sanction resolves and your foes perform their actions, first the next foe in turn order (or, if it’s a foe’s turn, that foe) chooses an untapped creature they control, then each other foe in turn order does the same, then all other creatures those players control are tapped at the same time. Foes will know choices made by earlier players when making their choices.")
        ruling("2018-06-08", "Friends perform their specified actions before foes. This means that a friend’s action may cause a triggered ability of a foe’s permanent to trigger before that foe’s action causes that permanent to leave the battlefield.")
        ruling("2018-06-08", "You may call a player a friend or a foe even if that player will be instructed to perform an impossible action. For example, for Regna’s Sanction, a foe may control no untapped creatures.")
        ruling("2018-06-08", "Players can’t take actions in between the time that friends perform their actions and the time that foes perform theirs. If any abilities trigger from friends performing actions, those triggers won’t be put onto the stack until the foes perform their actions and the spell finishes resolving.")
        ruling("2018-06-08", "You make this choice for yourself as well as each other player. In some rare cases, you may wish to call yourself (or your teammate in a Two-Headed Giant game) a foe. You can do that.")
    }
}
