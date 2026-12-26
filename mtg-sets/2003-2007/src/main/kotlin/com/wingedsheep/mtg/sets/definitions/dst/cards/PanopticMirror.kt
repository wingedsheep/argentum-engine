package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PanopticMirror = card("Panoptic Mirror") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Imprint — {X}, {T}: You may exile an instant or sorcery card with mana value X from your hand.\n" +
        "At the beginning of your upkeep, you may copy a card exiled with this artifact. If you do, you " +
        "may cast the copy without paying its mana cost."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        effect = Effects.May(
            Patterns.Hand.revealHandAndExileChosen(
                target = EffectTarget.Controller,
                filter = GameObjectFilter.InstantOrSorcery.manaValueEqualsX(),
                prompt = "Choose an instant or sorcery card with mana value X to exile",
                revealHand = false,
                linkToSource = true
            )
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(
            Effects.Pipeline {
                val imprinted = gather(CardSource.FromLinkedExile())
                val copies = copyCards(chooseExactly(1, imprinted, prompt = "Choose an exiled card to copy"))
                run(Effects.May(Effects.CastFromCollectionWithoutPayingCost(copies)))
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "136"
        artist = "Glen Angus"
        imageUri = "https://cards.scryfall.io/normal/front/5/0/50e945b0-e919-41bb-9bc5-f71ad531e8f1.jpg?1797246747"
        ruling("2017-04-18", "To imprint a split card, you pay X equal to card's mana value, determined by the combined mana cost of its two halves. If the copied card is a split card, you choose which one side of it to cast, but you can't cast both sides.")
        ruling("2005-03-01", "The creation of the copy and then the casting of the copy are both optional.")
        ruling("2004-12-01", "The triggered ability triggers only once each upkeep, not once per imprinted card. If no cards are imprinted on Panoptic Mirror when the triggered ability resolves, it does nothing.")
        ruling("2004-12-01", "As Panoptic Mirror's triggered ability resolves, it allows you to create a copy of one of the instant or sorcery cards imprinted on Panoptic Mirror in the Exile zone (that's where the imprinted card is) and then cast it without paying its mana cost.")
        ruling("2004-12-01", "Exiling a card when the activated ability resolves is optional. If you choose to exile a card, you can exile only a card with mana value equal to X.")
        ruling("2004-12-01", "You may imprint a card on Panoptic Mirror in response to the upkeep-triggered ability. If you do, that card is available to copy when the triggered ability resolves.")
        ruling("2004-12-01", "You don't pay the spell's mana cost. If the spell has X in its mana cost, X is 0. You do pay any additional costs for that spell. You can't use any alternative costs.")
    }
}
