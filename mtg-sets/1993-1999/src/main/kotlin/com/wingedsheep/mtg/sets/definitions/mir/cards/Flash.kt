package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val Flash = card("Flash") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "You may put a creature card from your hand onto the battlefield. If you do, sacrifice it unless " +
        "you pay its mana cost reduced by {2}."

    spell {
        effect = Effects.Pipeline {
            val creatures = gather(CardSource.FromZone(Zone.HAND, Player.You, GameObjectFilter.Creature))
            val chosen = chooseUpTo(1, creatures, prompt = "Put a creature card onto the battlefield?")
            val entered = moveTracked(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            ifNotEmpty(entered) {
                val creature = entered.asTarget(0)
                run(Effects.MayPay(
                    cost = Effects.PayManaCostOf(creature, genericReduction = 2),
                    then = Effects.Nothing,
                    otherwise = Effects.SacrificeTarget(creature)
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "66"
        artist = "David Ho"
        imageUri = "https://cards.scryfall.io/normal/front/6/3/63af3c26-5b1f-46f6-9aa2-036c615bf5ea.jpg?1783947110"
        ruling("2018-03-16", "If the creature has {X} in its mana cost, X is considered to be 0.")
        ruling("2018-03-16", "Only the generic mana in that creature's mana cost is reduced. For example, if that creature's mana cost is {1}{R}, you'll have to pay {R} to keep it.")
        ruling("2018-03-16", "The creature enters the battlefield, so it will trigger enters-the-battlefield abilities even if you choose not to pay.")
        ruling("2018-03-16", "If you choose not to pay, the creature is sacrificed immediately. No player will get priority in between the creature entering the battlefield and being sacrificed. Sacrificing the creature this way will trigger any abilities that trigger when it leaves the battlefield, and those abilities will be put onto the stack at the same time as those that triggered when it entered the battlefield.")
    }
}
