package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SmugglersBuggy = card("Smuggler's Buggy") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact — Vehicle"
    power = 5
    toughness = 5
    oracleText = "Hideaway 4 (When this artifact enters, look at the top four cards of your library, exile one face " +
        "down, then put the rest on the bottom in a random order.)\n" +
        "Whenever this Vehicle deals combat damage to a player, you may cast the exiled card without " +
        "paying its mana cost. If you do, return this Vehicle to its owner's hand.\n" +
        "Crew 2"

    keywordAbility(KeywordAbility.hideaway(4))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(4))
            val (chosen, rest) = chooseExactlySplit(1, cards, prompt = "Choose a card to exile face down")
            exile(chosen, faceDown = FaceDownMode.HIDDEN, linkToSource = true)
            toLibraryBottom(rest, order = CardOrder.Random)
        }
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val hidden = gather(CardSource.FromLinkedExile())
            val cast = runStoringCollection { Effects.CastFromCollectionWithoutPayingCost(hidden, storeCastTo = it) }
            ifNotEmpty(cast) { run(Effects.ReturnToHand(EffectTarget.Self)) }
        }
    }

    keywordAbility(KeywordAbility.crew(2))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "84"
        artist = "James Paick"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c635ea1-6395-4b28-86e7-6e136c95ca8a.jpg?1783923344"
        ruling("2022-04-29", "Any player who has controlled a permanent with a hideaway ability since a card was exiled with it may look at that card.")
        ruling("2022-04-29", "Previously, permanents with hideaway entered the battlefield tapped. This ability has been removed from the definition of hideaway. Older cards have received errata to have an additional paragraph that reads \"[This permanent] enters the battlefield tapped,\" and they now have hideaway 4.")
        ruling("2022-04-29", "\"Hideaway N\" means \"When this permanent enters the battlefield, look at the top N cards of your library. Exile one of them face down and put the rest on the bottom of your library in a random order. The exiled card gains 'The player who controls the permanent that exiled this card may look at this card in the exile zone.'\"")
        ruling("2022-04-29", "Hideaway now causes you to put the rest of the cards on the bottom of your library in a random order instead of any order.")
    }
}
