package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

val PreferredSelection = card("Preferred Selection") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, look at the top two cards of your library. You may sacrifice " +
        "this enchantment and pay {2}{G}{G}. If you do, put one of those cards into your hand. If you " +
        "don't, put one of those cards on the bottom of your library."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(2))
            run(Effects.MayPay(
                cost = Effects.PayMana("{2}{G}{G}") then SacrificeSelfEffect,
                then = Effects.Pipeline {
                    val chosen = chooseExactly(1, from = cards, prompt = "Choose a card to put into your hand")
                    toHand(chosen)
                },
                otherwise = Effects.Pipeline {
                    val chosen = chooseExactly(1, from = cards, prompt = "Choose a card to put on the bottom of your library")
                    toLibraryBottom(chosen)
                },
                descriptionOverride = "Sacrifice this enchantment and pay {2}{G}{G} to put one of these cards into your hand?"
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "233"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/5/9/59ce9668-78ef-44a5-ba9c-49fa740b8cb5.jpg?1783947062"
        ruling("2005-11-01", "This is no longer a draw, it’s simply putting the card into your hand.")
    }
}
