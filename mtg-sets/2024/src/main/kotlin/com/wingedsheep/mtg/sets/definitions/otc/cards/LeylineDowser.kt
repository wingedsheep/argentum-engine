package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LeylineDowser = card("Leyline Dowser") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{1}, {T}: Mill a card. You may put an instant or sorcery card milled this way into your hand.\n" +
        "Tap an untapped legendary creature you control: Untap this artifact."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        effect = Effects.Pipeline {
            val milled = mill(1)
            val card = chooseUpTo(
                1, from = milled, filter = GameObjectFilter.InstantOrSorcery, showAllCards = true,
                prompt = "You may put an instant or sorcery card into your hand",
                selectedLabel = "Put in hand", remainderLabel = "Leave in graveyard"
            )
            toHand(card)
        }
    }

    activatedAbility {
        cost = Costs.TapPermanents(1, GameObjectFilter.Creature.legendary())
        effect = Effects.Untap(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Diana Cearley"
        flavorText = "\"Of course it works. What does it find? That's a surprise for a lucky buyer like yourself.\"\n—Honest Rutstein"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd08616b-84a0-4e82-8bd8-a228e4c57be6.jpg?1783911961"
        ruling("2024-04-12", "You can tap any untapped legendary creature you control, including one you haven’t controlled continuously since the beginning of your most recent turn, to pay the cost of Leyline Dowser’s second activated ability.")
    }
}
