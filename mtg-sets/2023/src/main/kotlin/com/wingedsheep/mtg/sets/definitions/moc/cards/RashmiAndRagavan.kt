package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.DynamicAmount

val RashmiAndRagavan = card("Rashmi and Ragavan") {
    manaCost = "{1}{G}{U}{R}"
    colorIdentity = "URG"
    typeLine = "Legendary Creature — Elf Monkey"
    power = 2
    toughness = 4
    oracleText = "Whenever you cast your first spell during each of your turns, exile the top card of target " +
        "opponent's library and create a Treasure token. Then you may cast the exiled card without paying " +
        "its mana cost if it's a spell with mana value less than the number of artifacts you control. If " +
        "you don't cast it this way, you may cast it this turn."

    triggeredAbility {
        trigger = Triggers.you.castsNth(1)
        triggerRestriction = Conditions.IsYourTurn
        target(Targets.Opponent)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, Player.TargetOpponent))
            exile(top, Player.TargetOpponent)
            run(Effects.CreateTreasure())
            val limit = DynamicAmount.Subtract(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).count(), DynamicAmounts.fixed(1))
            castOneForFree(top, filter = GameObjectFilter.Any.manaValueAtMostDynamic(limit))
            run(Effects.GrantMayPlayFromExile(top, nonLandOnly = true))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "8"
        artist = "Joshua Cairos"
        imageUri = "https://cards.scryfall.io/normal/front/3/0/30b2f2fd-8087-4fa8-9eb7-bf9b89a5dfb9.jpg?1783917291"
        ruling("2023-04-14", "Rashmi and Ragavan’s ability resolves before the spell that caused it to trigger, but not before you have to pay for the original spell. You won’t be able to use the Treasure token you create to pay for it.")
        ruling("2023-04-14", "If you cast a spell without paying its mana cost, you can’t choose to cast it for any alternative costs. You can, however, pay any additional costs. If the spell has any mandatory additional costs, you must pay those.")
        ruling("2023-04-14", "Check the number of artifacts you control as the ability resolves, including the Treasure token you just created, to see if you can cast the exiled card without paying its mana cost.")
        ruling("2023-04-14", "Rashmi and Ragavan has to be on the battlefield at the moment you cast your first spell. Notably, on the turn you cast Rashmi and Ragavan, the ability won’t trigger for you that turn. If a spell causes Rashmi and Ragavan to leave the battlefield as an additional cost to cast it, the ability won’t trigger.")
        ruling("2023-04-14", "If you cast the spell without paying its mana cost, you do so during the resolution of the triggered ability. Timing restrictions of that spell based on card type are ignored. It will resolve before the spell that caused the ability to trigger.")
        ruling("2023-04-14", "If the spell has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2023-04-14", "If you don’t cast the card at all, it remains exiled.")
        ruling("2023-04-14", "If you don’t cast it without paying its mana cost but rather cast it later in the turn, you must pay its costs, and you must follow all applicable timing rules. For example, if the card is a creature card, you can cast that card by paying its mana cost only during your main phase while the stack is empty.")
    }
}
