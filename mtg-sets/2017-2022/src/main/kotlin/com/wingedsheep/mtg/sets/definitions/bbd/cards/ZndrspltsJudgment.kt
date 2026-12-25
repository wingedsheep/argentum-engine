package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ZndrspltsJudgment = card("Zndrsplt's Judgment") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "For each player, choose friend or foe. Each friend creates a token that's a copy of a creature " +
        "they control. Each foe returns a creature they control to its owner's hand."

    spell {
        effect = Effects.Pipeline {
            // Every label first, then the friends act together, then the foes (2018-06-08 ruling).
            val friends = collectFrom(Player.EachStartingWithYou) {
                runStoringCollection { key ->
                    Effects.ChooseAction(
                        choices = listOf(EffectChoice("{player} is a friend", Effects.StorePlayerIn(key)), EffectChoice("{player} is a foe", Effects.Nothing)),
                        player = EffectTarget.PlayerRef(Player.ControllerOfSource)
                    )
                }
            }
            val foes = exclude(collectFrom(Player.Each) { storePlayer() }, friends)
            val copied = collectFrom(friends.asPlayers) {
                chooseExactly(1, gather(GameObjectFilter.Creature.youControl()), prompt = "Choose a creature to copy", useTargetingUI = true)
            }
            run(Effects.ForEachInCollection(copied, Effects.CreateTokenCopyOfTarget(
                EffectTarget.IterationEntity, controller = EffectTarget.PlayerRef(Player.ControllerOfIterationEntity)
            )))
            toHand(collectFrom(foes.asPlayers) {
                chooseExactly(1, gather(GameObjectFilter.Creature.youControl()), prompt = "Choose a creature to return to hand", useTargetingUI = true)
            })
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Bayard Wu"
        flavorText = "Zndrsplt retired from officiating when she teamed up with Okaun, but she still knows the penalties better than anyone else."
        imageUri = "https://cards.scryfall.io/normal/front/1/7/17eed02c-e2af-4642-b411-1b20494109a7.jpg?1783934864"
        ruling("2018-06-08", "Friends perform their specified actions before foes. This means that a friend's action may cause a triggered ability of a foe's permanent to trigger before that foe's action causes that permanent to leave the battlefield.")
        ruling("2018-06-08", "You may call a player a friend or a foe even if that player will be instructed to perform an impossible action. For example, for Regna's Sanction, a foe may control no untapped creatures.")
        ruling("2018-06-08", "When Zndrsplt's Judgment resolves and you choose friend or foe, first the next friend in turn order (or, if it's a friend's turn, that friend) chooses a creature they control, then each other friend in turn order does the same, then each of those players create a token at the same time. Friends will know choices made by earlier players when making their choices. Repeat this process for foes, who choose a creature one at a time and then return them all to their owners' hands at the same time.")
        ruling("2018-06-08", "If the copied creature is a token, the token that's created copies the original characteristics of that token as stated by the effect that created the token.")
        ruling("2018-06-08", "Players can't take actions in between the time that friends perform their actions and the time that foes perform theirs. If any abilities trigger from friends performing actions, those triggers won't be put onto the stack until the foes perform their actions and the spell finishes resolving.")
        ruling("2018-06-08", "If the copied creature is copying something else (for example, if the copied creature is an Evil Twin), then the token enters the battlefield as whatever that creature copied.")
        ruling("2018-06-08", "The designation of friend or foe is only relevant to the spell that asks you to choose. A player you call your friend doesn't become your teammate, and the next “friend or foe” spell you cast could name that player your foe.")
        ruling("2018-06-08", "You make this choice for yourself as well as each other player. In some rare cases, you may wish to call yourself (or your teammate in a Two-Headed Giant game) a foe. You can do that.")
        ruling("2018-06-08", "Any enters-the-battlefield abilities of the copied creature will trigger when the token enters the battlefield. Any “as [this creature] enters the battlefield” or “[this creature] enters the battlefield with” abilities of the chosen creature will also work.")
        ruling("2018-06-08", "If the copied creature has {X} in its mana cost, X is considered to be 0.")
        ruling("2018-06-08", "Each token copies exactly what is printed on the original creature and nothing else (unless that creature is copying something else or is a token; see below). It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, or so on.")
    }
}
