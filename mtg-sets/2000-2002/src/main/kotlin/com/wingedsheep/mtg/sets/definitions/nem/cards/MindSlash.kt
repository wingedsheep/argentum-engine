package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser

val MindSlash = card("Mind Slash") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "{B}, Sacrifice a creature: Target opponent reveals their hand. You choose a card from it. That " +
        "player discards that card. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.Sacrifice(GameObjectFilter.Creature))
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            run(Effects.RevealHand(t))
            val hand = gather(CardSource.FromZone(Zone.HAND, t.asPlayer))
            val chosen = chooseExactly(
                1, from = hand, chooser = Chooser.Controller,
                prompt = "Choose a card to discard", alwaysPrompt = true, showAllCards = true
            )
            discard(chosen, t.asPlayer)
        }
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "59"
        artist = "Adam Rex"
        flavorText = "\"I can't think with all that screaming.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8bece38b-e09e-4666-95b6-5e5b05867cd5.jpg?1783945827"
    }
}
