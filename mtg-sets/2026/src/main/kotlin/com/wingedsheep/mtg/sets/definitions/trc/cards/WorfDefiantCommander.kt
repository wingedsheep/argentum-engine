package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry

val WorfDefiantCommander = card("Worf, Defiant Commander") {
    manaCost = "{2}{R}{W}{B}"
    colorIdentity = "WBR"
    typeLine = "Legendary Creature — Klingon Warrior Officer"
    power = 3
    toughness = 4
    oracleText = "When Worf enters, create a 2/1 red Klingon Warrior creature token with haste.\n" +
        "Battlefront — Whenever you attack, exile the top X cards of your library, where X is the number " +
        "of opponents you attacked this turn. Until the end of your next turn, you may play those cards."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 2, toughness = 1, count = 1,
            creatureTypes = setOf("Klingon", "Warrior"),
            colors = setOf(Color.RED),
            keywords = setOf(Keyword.HASTE),
            imageUri = "https://cards.scryfall.io/normal/front/b/7/b7897f31-509e-4099-b9b4-c6214b80f29d.jpg?1793364577"
        )
    }

    triggeredAbility {
        trigger = Triggers.you.attacks()
        effect = Patterns.Exile.impulse(DynamicAmounts.opponentsAttackedThisTurn(), MayPlayExpiry.UntilEndOfNextTurn)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "Flavio Greco Paglia"
        imageUri = "https://cards.scryfall.io/normal/front/d/a/da030114-a4ee-46d7-a6fd-6c0d8e779bcf.jpg?1792507927"
        ruling("2026-10-07", "You pay all costs and follow all timing rules for cards played this way. For example, if an exiled card is a land card, you may play it only during your main phase while the stack is empty and only if you have an available land play remaining.")
        ruling("2026-10-07", "Opponents you attacked this turn that left the game later in the turn are still counted by battlefront abilities. For example, if you attack three opponents and one of them loses the game as a result, then you cast Own the Day during your second main phase, it will cost {3} less to cast.")
        ruling("2026-10-07", "Battlefront abilities won't count an opponent if you attacked only planeswalkers that player controlled and/or battles that player protected and not the player themself.")
    }
}
