package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EtherealForager = card("Ethereal Forager") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Elemental Whale"
    power = 3
    toughness = 3
    oracleText = "Delve (Each card you exile from your graveyard while casting this spell pays for {1}.)\n" +
        "Flying\n" +
        "Whenever this creature attacks, you may return an instant or sorcery card exiled with this " +
        "creature to its owner's hand."

    keywords(Keyword.DELVE, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val exiled = gather(CardSource.FromLinkedExile())
            val chosen = chooseUpTo(
                1, exiled,
                filter = GameObjectFilter.InstantOrSorcery,
                prompt = "Return an instant or sorcery card exiled with this creature?",
            )
            run(Effects.ForEachInCollection(chosen, Effects.ReturnToHand(EffectTarget.IterationEntity)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Nicholas Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97543d69-547e-41f8-9a4f-908e5eb0ee4a.jpg?1783931220"
        ruling("2020-04-17", "If Ethereal Forager leaves the battlefield while its triggered ability is on the stack, that ability can still find the cards exiled with Ethereal Forager’s delve ability.")
        ruling("2020-04-17", "After Ethereal Forager’s triggered ability resolves, players will have priority to cast spells (such as the card you returned to your hand, if it’s legal to do so) before blockers are declared.")
        ruling("2021-03-19", "Because delve isn’t an alternative cost, it can be used in conjunction with alternative costs, such as flashback. It can also be used to pay for additional costs that include generic mana.")
        ruling("2021-03-19", "You can exile cards to pay only for generic mana, and you can’t exile more cards than the generic mana requirement of a spell with delve. For example, you can’t exile more than seven cards from your graveyard to cast Treasure Cruise unless an effect has increased its cost.")
        ruling("2021-03-19", "Delve doesn’t change a spell’s mana cost or mana value. For example, Treasure Cruise’s mana value is 8 even if you exiled three cards to cast it.")
    }
}
