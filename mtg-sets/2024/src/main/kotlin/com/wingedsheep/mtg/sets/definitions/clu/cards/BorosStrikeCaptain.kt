package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.references.Player

val BorosStrikeCaptain = card("Boros Strike-Captain") {
    manaCost = "{1}{R/W}{R/W}"
    colorIdentity = "RW"
    typeLine = "Creature — Minotaur Soldier"
    power = 3
    toughness = 3
    oracleText = "Battalion — Whenever this creature and at least two other creatures attack, exile the top card of your library. During any turn you attacked with three or more creatures, you may play that card."

    triggeredAbility {
        trigger = Triggers.self.attacks(setOf(AttackPredicate.AttackerCountAtLeast(3)))
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, Player.You))
            exile(top)
            run(Effects.GrantMayPlayFromExile(
                top, expiry = MayPlayExpiry.Permanent,
                condition = Conditions.YouAttackedWithCreaturesThisTurn(GameObjectFilter.Creature, atLeast = 3)
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Alexander Forssberg"
        flavorText = "\"Keep up with me, comrades, or I cannot guarantee you a fair share of the fracas.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/1/11fab2c1-250a-44f7-a187-ee0352b81569.jpg?1783912577"
        ruling("2024-02-02", "Once a battalion ability has triggered, it doesn't matter how many creatures are still attacking when that ability resolves.")
        ruling("2024-02-02", "Similarly, once you attack with three or more creatures in a single turn, you can still play the exiled card that turn no matter what happens to those creatures.")
        ruling("2024-02-02", "If Boros Strike-Captain leaves the battlefield, the effect allowing you to play the exiled card if you attacked with three or more creatures continues to apply, even during later turns, as long as you attack with three or more creatures during those later turns.")
        ruling("2024-02-02", "The three attacking creatures don't have to be attacking the same player, planeswalker, or battle.")
        ruling("2024-02-02", "You pay all costs and follow all normal timing rules for a card played this way. For example, if the exiled card is a land card, you may play it only during your main phase while the stack is empty.")
    }
}
