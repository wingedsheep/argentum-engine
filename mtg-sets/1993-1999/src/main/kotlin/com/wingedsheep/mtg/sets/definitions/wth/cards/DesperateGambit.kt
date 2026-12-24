package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.PreventionDirection

val DesperateGambit = card("Desperate Gambit") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Choose a source you control and flip a coin. If you win the flip, the next time that source would " +
        "deal damage this turn, it deals double that damage instead. If you lose the flip, the next time " +
        "it would deal damage this turn, prevent that damage."

    spell {
        effect = Effects.Pipeline {
            val source = chooseDamageSource(GameObjectFilter.Any.youControl())
            run(Effects.FlipCoin(
                wonEffect = Effects.DoubleNextDamageFrom(source.asTarget),
                lostEffect = Effects.PreventDamage(
                    target = source.asTarget,
                    direction = PreventionDirection.FromTarget,
                    nextInstanceOnly = true
                )
            ))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "96"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f4245160-274e-4c39-9bcd-c64e9a44dfdb.jpg?1783946727"
        ruling("2008-04-01", "The chosen source may be a permanent, a spell on the stack, or anything referred to by something on the stack (such as a Prodigal Pyromancer that’s left the battlefield while its ability is still on the stack)")
        ruling("2004-10-04", "The coin is flipped during resolution of this spell, so you know in advance what will happen when the source deals damage the next time.")
    }
}
