package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Spellbound Dragon
 * {3}{U}{R}
 * Creature — Dragon
 * 5/5
 * Flying
 * Whenever this creature attacks, draw a card, then discard a card. This creature gets +X/+0 until
 * end of turn, where X is the discarded card's mana value.
 *
 * The discard is a chosen pipeline pick so its mana value can be read after it hits the graveyard;
 * an empty hand discards nothing and X reads as 0.
 */
val SpellboundDragon = card("Spellbound Dragon") {
    manaCost = "{3}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Creature — Dragon"
    power = 3
    toughness = 5
    oracleText = "Flying\n" +
        "Whenever this creature attacks, draw a card, then discard a card. This creature gets +X/+0 " +
        "until end of turn, where X is the discarded card's mana value."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.DrawCards(1) then Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, Player.You))
            val discarded = chooseExactly(1, from = hand, prompt = "Choose a card to discard")
            discard(discarded)
            run(Effects.ModifyStats(DynamicAmounts.manaValueOf(discarded), DynamicAmounts.fixed(0), EffectTarget.Self))
        }
        description = "Whenever this creature attacks, draw a card, then discard a card. This creature " +
            "gets +X/+0 until end of turn, where X is the discarded card's mana value."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "90"
        artist = "Jesper Ejsing"
        flavorText = "A king in Jund, a serf in Esper."
        imageUri = "https://cards.scryfall.io/normal/front/5/5/551518b7-1b71-4fa6-8828-5ae08eab1887.jpg?1783942421"
        ruling("2009-05-01", "You'll discard a card even if some other effect replaces the draw.")
    }
}
