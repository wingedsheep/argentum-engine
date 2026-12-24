package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val StellaLeeWildCard = card("Stella Lee, Wild Card") {
    manaCost = "{1}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Human Rogue"
    power = 2
    toughness = 4
    oracleText = "Whenever you cast your second spell each turn, exile the top card of your library. Until the end " +
        "of your next turn, you may play that card.\n" +
        "{T}: Copy target instant or sorcery spell you control. You may choose new targets for the copy. " +
        "Activate only if you've cast three or more spells this turn."

    triggeredAbility {
        trigger = Triggers.you.castsNth(2)
        effect = Patterns.Exile.impulse(1, MayPlayExpiry.UntilEndOfNextTurn)
    }

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.InstantOrSorcerySpellOnStack.youControl())
        effect = Effects.CopyTargetSpell(t)
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.YouCastSpellsThisTurn(atLeast = 3)))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "3"
        artist = "Fajareka Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/2/a/2a8a7696-b5d9-4378-9d5c-2c9007e4df63.jpg?1783911971"
        ruling("2024-04-12", "The copy created by Stella Lee’s last ability will have the same targets as the spell it’s copying unless you choose new ones. You may change any number of the targets, including all of them or none of them. The new targets must be legal.")
        ruling("2024-04-12", "The copy made by Stella Lee’s last ability is created on the stack, so it’s not “cast.”")
        ruling("2024-04-12", "You pay all costs and follow all normal timing rules for cards played from exile with Stella Lee’s first ability. For example, if the exiled card is a land card, you may play it only during your main phase while the stack is empty.")
        ruling("2024-04-12", "If the copied spell is modal (that is, it says “Choose one —” or the like), the copy will have the same mode or modes. You can’t choose different ones.")
        ruling("2024-04-12", "If a spell that’s copied has an X whose value was determined as it was cast, the copy will have the same value of X.")
        ruling("2024-04-12", "If the copied spell divides damage or distributes counters among a number of targets, the division and number of targets can’t be changed. If you choose new targets, you must choose the same number of targets.")
        ruling("2024-04-12", "You can’t choose to pay any additional costs for the copy. However, effects based on any additional costs that were paid for the original spell are copied as though those same costs were paid for the copy too.")
        ruling("2024-04-12", "Spells that were cast before Stella Lee entered the battlefield count. If Stella Lee was the first spell you cast this turn, the next spell you cast this turn is your second spell.")
    }
}
