package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.effects.CopySourceRead
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShadowKin = card("Shadow Kin") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shapeshifter"
    power = 2
    toughness = 2
    oracleText = "Flash\n" +
        "At the beginning of your upkeep, each player mills three cards. You may exile a creature card " +
        "from among the cards milled this way. If you do, this creature becomes a copy of that card, " +
        "except it has this ability."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val milled = collectFrom(Player.Each) { mill(3) }
            val chosen = chooseUpTo(
                1, milled,
                filter = GameObjectFilter.Creature.currentlyIn(Zone.GRAVEYARD),
                prompt = "You may exile a milled creature card for Shadow Kin to copy"
            )
            val exiled = moveTracked(chosen, CardDestination.ToZone(Zone.EXILE))
            ifNotEmpty(exiled) {
                run(Effects.EachPermanentBecomesCopyOfTarget(
                    target = exiled.asTarget,
                    affected = EffectTarget.Self,
                    sourceRead = CopySourceRead.CARD,
                    exceptions = CopyExceptions(retainResolvingTriggeredAbility = true)
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Irvin Rodriguez"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/00ca621f-c409-4255-828b-c9957e82c06f.jpg?1783925380"
    }
}
