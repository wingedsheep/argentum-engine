package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.references.Player

val ZirilanOfTheClaw = card("Zirilan of the Claw") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Lizard Shaman"
    power = 3
    toughness = 4
    oracleText = "{1}{R}{R}, {T}: Search your library for a Dragon permanent card, put that card onto the " +
        "battlefield, then shuffle. That Dragon gains haste until end of turn. Exile it at the beginning " +
        "of the next end step."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{R}{R}"), Costs.Tap)
        effect = Effects.Pipeline {
            val dragons = gather(
                CardSource.FromZone(Zone.LIBRARY, Player.You, GameObjectFilter.Permanent.withSubtype("Dragon")),
                search = true
            )
            val found = chooseUpTo(1, from = dragons, prompt = "Choose a Dragon permanent card")
            val dragon = moveTracked(found, CardDestination.ToZone(Zone.BATTLEFIELD))
            run(Effects.ShuffleLibrary())
            run(EmitLibrarySearchedEventEffect)
            ifNotEmpty(dragon) {
                run(Effects.GrantKeyword(Keyword.HASTE, dragon.asTarget(0)))
                run(Effects.CreateDelayedTrigger(
                    step = Step.END,
                    effect = Effects.Exile(dragon.asTarget(0)),
                    carry = listOf(dragon)
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "204"
        artist = "Andrew Robinson"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a105b7f4-c93b-4b54-acf8-7212907d9cd6.jpg?1783947070"
        ruling("2009-10-01", "If the Dragon is put onto the battlefield and then phases out, the “exile it” ability will still apply. It will trigger at the beginning of the next End step and exile the Dragon if it has phased back in. If the Dragon is still phased out, then it cannot be exiled so ability won’t do anything.")
        ruling("2004-10-04", "Because the “search” requires you to find a card with certain characteristics, you don’t have to find the card if you don’t want to.")
    }
}
