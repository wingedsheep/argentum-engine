package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModeOption
import com.wingedsheep.sdk.scripting.conditions.SourceChosenModeIs
import com.wingedsheep.sdk.scripting.effects.CardDestination

val PhenomenonInvestigators = card("Phenomenon Investigators") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Creature — Human Detective"
    power = 3
    toughness = 4
    oracleText = "As this creature enters, choose Believe or Doubt.\n" +
        "• Believe — Whenever a nontoken creature you control dies, create a 2/2 black Horror enchantment " +
        "creature token.\n" +
        "• Doubt — At the beginning of your end step, you may return a nonland permanent you own to your " +
        "hand. If you do, draw a card."

    replacementEffect(
        EntersWithChoice(
            choiceType = ChoiceType.MODE,
            modeOptions = listOf(
                ModeOption("believe", "Believe", "Create a Horror when a nontoken creature you control dies."),
                ModeOption("doubt", "Doubt", "Return a nonland permanent at your end step to draw a card.")
            )
        )
    )

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.nontoken().youControl()).dies()
        triggerRestriction = SourceChosenModeIs("believe")
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Horror"),
            colors = setOf(Color.BLACK),
            enchantmentToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/3/6/36bb6907-e7d7-4f99-966a-ab09ca130fb8.jpg?1783909264"
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        triggerRestriction = SourceChosenModeIs("doubt")
        effect = Effects.Pipeline {
            val chosen = chooseUpTo(
                1, gather(GameObjectFilter.NonlandPermanent.ownedByYou()),
                prompt = "You may return a permanent to your hand to draw a card", useTargetingUI = true
            )
            val returned = moveTracked(chosen, CardDestination.ToZone(Zone.HAND))
            run(Effects.If(whenMatches(returned), Effects.DrawCards(1)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Viko Menezes"
        imageUri = "https://cards.scryfall.io/normal/front/5/7/57195155-6bdf-43c3-9f2e-11c31aef6b9c.jpg?1794587813"
        ruling("2024-09-20", "If you somehow control Phenomenon Investigators and no choice was made for it (perhaps because another permanent on the battlefield became a copy of it, or it was manifested and later turned face up), it has neither of the two triggered abilities, no matter how much you want to believe (or doubt).")
    }
}
