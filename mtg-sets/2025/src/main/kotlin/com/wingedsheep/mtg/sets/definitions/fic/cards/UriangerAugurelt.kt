package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate

val UriangerAugurelt = card("Urianger Augurelt") {
    manaCost = "{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Elf Advisor"
    power = 1
    toughness = 3
    oracleText = "Whenever you play a land from exile or cast a spell from exile, you gain 2 life.\n" +
        "Draw Arcanum — {T}: Look at the top card of your library. You may exile it face down.\n" +
        "Play Arcanum — {T}: Until end of turn, you may play cards exiled with Urianger Augurelt. Spells " +
        "you cast this way cost {2} less to cast."

    triggeredAbility {
        trigger = Triggers.or(
            Triggers.you.playsLandFrom(Zone.EXILE),
            Triggers.you.casts(requires = setOf(SpellCastPredicate.CastFromZone(Zone.EXILE)))
        )
        effect = Effects.GainLife(2)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(1)))
            val card = chooseUpTo(1, top, prompt = "You may exile the card face down")
            move(card, CardDestination.ToZone(Zone.EXILE), linkToSource = true, faceDown = FaceDownMode.HIDDEN)
        }
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            val linked = gather(CardSource.FromLinkedExile())
            run(Effects.GrantMayPlayFromExile(linked, genericCostReduction = 2))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "96"
        artist = "Vilhelmas Banys"
        imageUri = "https://cards.scryfall.io/normal/front/4/4/44d44107-da15-41b9-8dfb-6335c1cbd83a.jpg?1783906341"
        ruling("2025-06-06", "The cost reduction applies only to generic mana in the total cost of spells you cast with the permission granted by Urianger Augurelt's last ability.")
        ruling("2025-06-06", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as a flashback cost), add any cost increases (such as kicker costs), then apply any cost reductions (such as that of Urianger Augurelt's last ability). The mana value of the spell is determined by only its mana cost, no matter what the total cost to cast that spell was.")
        ruling("2025-06-06", "Urianger Augurelt's first ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered or otherwise leaves the stack. (Playing a land doesn't use the stack.)")
        ruling("2025-06-06", "If one of the exiled cards is a land card, you may play it only if you have an available land play remaining this turn.")
        ruling("2025-06-06", "You pay all costs and follow all timing rules for cards played with the permission granted by Urianger Augurelt's last ability.")
    }
}
