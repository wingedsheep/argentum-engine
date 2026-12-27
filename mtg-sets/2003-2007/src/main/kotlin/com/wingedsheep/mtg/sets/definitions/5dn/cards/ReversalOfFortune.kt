package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource

val ReversalOfFortune = card("Reversal of Fortune") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Target opponent reveals their hand. You may copy an instant or sorcery card in it. If you do, you " +
        "may cast the copy without paying its mana cost."

    spell {
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            run(Effects.RevealHand(t))
            val hand = gather(CardSource.FromZone(Zone.HAND, t.asPlayer))
            val chosen = chooseUpTo(
                1, from = hand, filter = GameObjectFilter.InstantOrSorcery,
                prompt = "You may copy an instant or sorcery card",
                alwaysPrompt = true, showAllCards = true
            )
            castOneForFree(copyCards(chosen), prompt = "You may cast the copy without paying its mana cost")
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "77"
        artist = "Greg Hildebrandt"
        flavorText = "\"Why learn hundreds of spells when you can learn only one and use it to steal hundreds?\""
        imageUri = "https://cards.scryfall.io/normal/front/1/9/19cf87c0-369e-4ec2-bb9f-e8e29d63d448.jpg?1783944392"
        ruling("2005-03-01", "The creation of the copy and then the casting of the copy are both optional.")
        ruling("2004-12-01", "You cast the copy while this ability is resolving and still on the stack. Normally, you’re not allowed to cast spells or activate abilities at this time. Reversal of Fortune provides an exception.")
        ruling("2004-12-01", "You don’t pay the spell’s mana cost. If the spell has X in its mana cost, X is 0. You do pay any additional costs for that spell. You can’t use any alternative costs.")
        ruling("2004-12-01", "If the copied card is a split card, you may choose to cast either side of the split card but not both.")
        ruling("2004-12-01", "Reversal of Fortune creates a copy of the card in the other player’s hand, then allows you to cast the copy from that player’s hand without paying its mana cost.")
        ruling("2004-12-01", "You can’t cast the copy unless all of its targets, if any, can be chosen.")
        ruling("2004-12-01", "If you don’t want to cast the copy, you can choose not to; the copy ceases to exist the next time state-based actions are checked.")
        ruling("2004-12-01", "The spell is cast from your opponent’s hand, not yours, which can be important for some cards.")
        ruling("2004-12-01", "You can’t cast the copy if an effect prevents you from casting instants or sorceries, or from casting that particular instant or sorcery. It doesn’t matter whether your opponent can cast the card at this time; the only thing that matters is whether you can cast it.")
    }
}
