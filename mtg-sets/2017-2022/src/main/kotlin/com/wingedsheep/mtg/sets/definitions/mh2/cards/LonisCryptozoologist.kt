package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource

val LonisCryptozoologist = card("Lonis, Cryptozoologist") {
    manaCost = "{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Snake Elf Scout"
    power = 1
    toughness = 2
    oracleText = "Whenever another nontoken creature you control enters, investigate.\n" +
        "{T}, Sacrifice X Clues: Target opponent reveals the top X cards of their library. You may put a " +
        "nonland permanent card with mana value X or less from among them onto the battlefield under your " +
        "control. That player puts the rest on the bottom of their library in a random order."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl().nontoken()).enters()
        effect = Effects.Investigate()
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificePermanents(GameObjectFilter.Permanent.withSubtype("Clue"), minCount = 0))
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val revealed = gather(CardSource.TopOfLibrary(DynamicAmounts.xValue(), t.asPlayer), revealed = true)
            val eligible = filter(revealed, GameObjectFilter.NonlandPermanent.manaValueAtMostX())
            val chosen = chooseUpTo(1, eligible, prompt = "Put a nonland permanent onto the battlefield?")
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD))
            toLibraryBottom(exclude(revealed, chosen), t.asPlayer, CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "204"
        artist = "Andrew Mar"
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5dfd08da-6717-49ee-94ba-2562224f5baa.jpg?1783926813"
        ruling("2021-06-18", "You can't sacrifice a Clue to activate its own ability and also to activate the ability of Lonis, Cryptozoologist.")
        ruling("2021-06-18", "The token is named Clue Token and has the artifact subtype Clue. Clue isn't a creature type.")
        ruling("2021-06-18", "The tokens are normal artifacts. For example, one can be sacrificed to activate the ability of Breya's Apprentice and one can be the target of Break Ties.")
    }
}
