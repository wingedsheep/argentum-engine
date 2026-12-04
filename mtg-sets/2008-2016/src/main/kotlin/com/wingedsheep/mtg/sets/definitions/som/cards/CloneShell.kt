package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Clone Shell
 * {5}
 * Artifact Creature — Shapeshifter
 * 2/2
 *
 * Imprint — When this creature enters, look at the top four cards of your library, exile one face
 * down, then put the rest on the bottom of your library in any order.
 * When this creature dies, turn the exiled card face up. If it's a creature card, put it onto the
 * battlefield under your control.
 *
 * The imprint is the hideaway pipeline ([com.wingedsheep.mtg.sets.definitions.lrw.cards.WindbriskHeights])
 * with the rest ordered by the controller instead of at random: the pick is mandatory even with no
 * creature among the four (2020-08-07 ruling), and it lands face down in the Shell's linked-exile
 * pile. Nothing grants a look at it afterwards, so a player who later gains control of the Shell
 * can't see it (the ruling).
 *
 * The dies trigger reads that pile after the Shell has left (Hoarding Dragon's shape), turns it face
 * up where it is (The Creation of Avacyn's `turnFaceUp`), and moves only creature cards onto the
 * battlefield under the trigger controller's control; a noncreature card simply stays in exile, face
 * up (the ruling).
 */
val CloneShell = card("Clone Shell") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Shapeshifter"
    power = 2
    toughness = 2
    oracleText = "Imprint — When this creature enters, look at the top four cards of your library, exile one " +
        "face down, then put the rest on the bottom of your library in any order.\n" +
        "When this creature dies, turn the exiled card face up. If it's a creature card, put it onto the " +
        "battlefield under your control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val shellTop = gather(CardSource.TopOfLibrary(count = 4, player = Player.You))
            val (shellPicked, shellRest) = chooseExactlySplit(
                1,
                from = shellTop,
                prompt = "Choose a card to exile face down",
                selectedLabel = "Exile face down",
                remainderLabel = "Put on bottom of library"
            )
            exile(shellPicked, faceDown = FaceDownMode.HIDDEN, linkToSource = true)
            toLibraryBottom(shellRest, order = CardOrder.ControllerChooses)
        }
        description = "Imprint — When this creature enters, look at the top four cards of your library, exile " +
            "one face down, then put the rest on the bottom of your library in any order."
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.Pipeline {
            val shellExiled = gather(CardSource.FromLinkedExile())
            turnFaceUp(shellExiled)
            move(
                shellExiled,
                CardDestination.ToZone(Zone.BATTLEFIELD),
                filter = GameObjectFilter.Creature,
            )
        }
        description = "When this creature dies, turn the exiled card face up. If it's a creature card, put it " +
            "onto the battlefield under your control."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "143"
        artist = "Volkan Baǵa"
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cc386c6c-c27e-4673-96eb-1d004fd71993.jpg?1783941712"
        ruling(
            "2020-08-07",
            "As Clone Shell's first ability resolves, you must exile one of the cards you look at, even if none " +
                "of them is a creature card."
        )
        ruling(
            "2020-08-07",
            "As Clone Shell's second ability resolves, if the exiled card is not a creature card, it simply " +
                "remains in exile face up."
        )
        ruling(
            "2020-08-07",
            "If you gain control of another player's Clone Shell, you can't look at the face-down exiled card. " +
                "However, if Clone Shell dies, you turn that card face up and, if it's a creature card, you put " +
                "it onto the battlefield under your control."
        )
    }
}
