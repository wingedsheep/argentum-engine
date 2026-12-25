package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val MezzioMugger = card("Mezzio Mugger") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard Rogue"
    power = 3
    toughness = 3
    oracleText = "Whenever this creature attacks, exile the top card of each player's library. You may play those " +
        "cards this turn, and you may spend mana as though it were mana of any color to cast those spells.\n" +
        "Blitz {2}{R} (If you cast this spell for its blitz cost, it gains haste and \"When this creature " +
        "dies, draw a card.\" Sacrifice it at the beginning of the next end step.)"

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(1, Player.Each))
            exile(cards)
            run(Effects.GrantMayPlayFromExile(cards, withAnyManaColor = true))
        }
    }

    keywordAbility(KeywordAbility.blitz("{2}{R}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "49"
        artist = "Filipe Pagliuso"
        imageUri = "https://cards.scryfall.io/normal/front/7/6/768e84a3-41b9-4f54-ae29-e5c7ae109e9a.jpg?1783923359"
        ruling("2022-04-29", "You don't have to attack with the creature with blitz unless another ability says you do.")
        ruling("2022-04-29", "If you choose to pay the blitz cost rather than the mana cost, you're still casting the spell. It goes on the stack and can be responded to and countered. You can cast a creature spell for its blitz cost only if you could cast that creature spell. Most of the time, this means during your main phase when the stack is empty.")
        ruling("2022-04-29", "You must follow all normal timing rules for cards played this way. For example, you may play lands this way only during your main phase while no spells or abilities are on the stack and only if you haven't played a land yet this turn.")
        ruling("2022-04-29", "The triggered ability that lets its controller draw a card triggers when it dies for any reason, not just when you sacrifice it during the end step.")
        ruling("2022-04-29", "If a creature enters the battlefield as a copy of or becomes a copy of a creature whose blitz cost was paid, the copy won't have haste, won't be sacrificed, and its controller won't draw a card when it dies.")
        ruling("2022-04-29", "If you pay the blitz cost to cast a creature spell, that permanent will be sacrificed only if it's still on the battlefield when that triggered ability resolves. If it dies or goes to another zone before then, it will stay where it is.")
    }
}
