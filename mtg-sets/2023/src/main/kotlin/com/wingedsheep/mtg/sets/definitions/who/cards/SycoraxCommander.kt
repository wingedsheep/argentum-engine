package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SycoraxCommander = card("Sycorax Commander") {
    manaCost = "{2}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Alien Soldier"
    power = 4
    toughness = 2
    oracleText = "First strike, haste\n" +
        "Sanctified Rules of Combat — When this creature enters, each opponent faces a villainous choice — " +
        "That opponent discards all the cards in their hand, then draws that many cards minus one, or this " +
        "creature deals damage to that player equal to the number of cards in their hand."

    keywords(Keyword.FIRST_STRIKE, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachPlayer(Player.EachOpponent, Effects.VillainousChoice(listOf(
            EffectChoice("Discard your hand and draw one fewer card", Patterns.Hand.discardHand() then Effects.DrawCards(Patterns.Hand.discardedHand.count - 1)),
            EffectChoice("Take damage equal to your hand size", Effects.DealDamage(DynamicAmounts.cardsInYourHand(), EffectTarget.Controller))
        ), player = EffectTarget.Controller))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "161"
        artist = "L J Koh"
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3d27ceaf-f4cf-489b-b305-552a9d065584.jpg?1783914621"
        ruling("2023-10-13", "When a player faces a villainous choice, they first choose one of the two options, then all actions in the chosen option are performed.")
        ruling("2023-10-13", "A player facing a villainous choice can always choose either option, even if one or both of the options are impossible. For example, if one of the options is to sacrifice a creature, a player who controls no creatures can still choose that option.")
        ruling("2023-10-13", "If a spell or ability requires multiple players to face a villainous choice, the result is a little different from other effects in Magic. In that case, the first player in turn order makes their choice and the action for that choice is performed before the next player makes their choice. Then each of the remaining players repeat this process in turn order.")
    }
}
