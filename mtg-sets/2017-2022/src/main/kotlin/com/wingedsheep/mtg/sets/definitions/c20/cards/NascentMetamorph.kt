package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CopySourceRead
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NascentMetamorph = card("Nascent Metamorph") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shapeshifter"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature attacks or blocks, target opponent reveals cards from the top of their " +
        "library until they reveal a creature card. This creature becomes a copy of that card until end of " +
        "turn. Then that player puts all cards revealed this way on the bottom of their library in a " +
        "random order."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.attacks(), Triggers.self.blocks())
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val walk = gatherUntilMatch(GameObjectFilter.Creature, t.asPlayer)
            reveal(walk.revealed)
            ifNotEmpty(walk.match) {
                run(Effects.EachPermanentBecomesCopyOfTarget(
                    target = walk.match.asTarget,
                    affected = EffectTarget.Self,
                    duration = Duration.EndOfTurn,
                    sourceRead = CopySourceRead.CARD,
                ))
            }
            toLibraryBottom(walk.revealed, t.asPlayer, CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "36"
        artist = "Brian Valeza"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/61e7984b-8c20-4867-8045-4fb52cd6e2d4.jpg?1783931220"
        ruling("2020-04-17", "If Nascent Metamorph becomes a copy of a legendary card with the same name as a legendary permanent you control, you'll put one of them into its owner's graveyard.")
        ruling("2020-04-17", "If the target opponent has no creature cards in their library, Nascent Metamorph doesn't become a copy of anything. The cards are returned to that library in a random order.")
        ruling("2020-04-17", "If Nascent Metamorph becomes a copy of an object with a set of linked abilities (for example, one ability that exiles a card and another that refers to the card \"exiled with\" the object), that link only lasts as long as Nascent Metamorph is copying that object. If it stops being a copy of that object and then becomes a copy again later, the link is lost.")
        ruling("2020-04-17", "The creature card that Nascent Metamorph becomes a copy of is put onto the bottom of the library along with any other cards.")
        ruling("2020-04-17", "If another permanent becomes a copy of Nascent Metamorph, it will become whatever Nascent Metamorph is copying. It remains a copy when Nascent Metamorph's effect ends.")
        ruling("2020-04-17", "If an effect begins to apply to Nascent Metamorph before it becomes a copy, that effect will continue to apply.")
    }
}
