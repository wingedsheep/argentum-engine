package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CaitSithFortuneTeller = card("Cait Sith, Fortune Teller") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Artifact Creature — Cat Moogle"
    power = 3
    toughness = 3
    oracleText = "Lucky Slots — At the beginning of combat on your turn, scry 1, then exile the top card of your " +
        "library. You may play that card this turn. When you exile a card this way, target creature you " +
        "control gets +X/+0 until end of turn, where X is that card's mana value."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.Scry(1) then
            Effects.Pipeline {
            val card = impulse()
            ifNotEmpty(card) {
                run(Effects.ReflexiveTrigger(action = Effects.Nothing, optional = false) {
                    val t = target(TargetFilter.CreatureYouControl)
                    effect = Effects.ModifyStats(DynamicAmounts.manaValueOf(card), DynamicAmounts.fixed(0), t)
                })
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "54"
        artist = "Kevin Sidharta"
        flavorText = "\"I'm friend to one and all, thanks to my crystal ball!\""
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3e0f6c53-6bbf-4d4c-bbbf-4dab22297527.jpg?1783906357"
        ruling("2025-06-06", "The value of X is calculated only once, as the reflexive triggered ability resolves.")
        ruling("2025-06-06", "If the exiled card has {X} in its mana cost, X is 0 for the purpose of determining its mana value.")
        ruling("2025-06-06", "You pay all costs and follow all timing rules for cards played this way. For example, if the exiled card is a land card, you may play it only during your main phase while the stack is empty and only if you have an available land play remaining.")
        ruling("2025-06-06", "You don't choose a target for Cait Sith's ability at the time it triggers. Rather, a second \"reflexive\" ability triggers when you exile a card this way. You choose a target for that ability as it goes on the stack. Each player may respond to this triggered ability as normal.")
    }
}
