package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.references.Player

val DrEggman = card("Dr. Eggman") {
    manaCost = "{2}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Human Scientist"
    power = 3
    toughness = 6
    oracleText = "Flying\n" +
        "At the beginning of your end step, draw a card. Then each opponent faces a villainous choice — That player discards a card, or you may put a Construct, Robot, or Vehicle card from your hand onto the battlefield."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        // Each opponent makes and completes their choice before the next. Only the original
        // controller sees their hand and chooses whether to put a card onto the battlefield.
        val deploy = Patterns.Hand.putFromHand(
            GameObjectFilter.Permanent.withAnySubtype("Construct", "Robot", "Vehicle"),
            prompt = "You may put a Construct, Robot, or Vehicle card onto the battlefield."
        )
        effect = Effects.DrawCards(1) then Effects.ForEachPlayer(
            Player.EachOpponent,
            Effects.VillainousChoice(
                listOf(
                    EffectChoice("Discard a card", Effects.Discard()),
                    EffectChoice(
                        "Let Dr. Eggman's controller put a Construct, Robot, or Vehicle onto the battlefield",
                        Effects.ForEachPlayer(Player.ControllerOfSource, deploy)
                    )
                )
            )
        )
        description = "At the beginning of your end step, draw a card. Then each opponent faces a villainous choice — That player discards a card, or you may put a Construct, Robot, or Vehicle card from your hand onto the battlefield."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2084"
        artist = "Nathalie Fourdraine"
        imageUri = "https://cards.scryfall.io/normal/front/1/8/18602e92-69be-4626-a28a-463913108f42.jpg?1783906091"
    }
}
