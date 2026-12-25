package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ArmoredSkyhunter = card("Armored Skyhunter") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Cat Knight"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever this creature attacks, look at the top six cards of your library. You may put an Aura or " +
        "Equipment card from among them onto the battlefield. If an Equipment is put onto the battlefield " +
        "this way, you may attach it to a creature you control. Put the rest of those cards on the bottom " +
        "of your library in a random order."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(6))
            val equipment = GameObjectFilter.Artifact.withSubtype(Subtype.EQUIPMENT)
            val (chosen, rest) = chooseUpToSplit(
                1,
                from = cards,
                filter = GameObjectFilter.Enchantment.withSubtype(Subtype.AURA) or equipment,
                prompt = "You may put an Aura or Equipment onto the battlefield",
            )
            val entered = moveTracked(chosen, CardDestination.ToZone(Zone.BATTLEFIELD))
            val gear = filter(entered, equipment)
            run(Effects.ForEachInCollection(gear, Effects.May(
                Effects.AttachToChosenHost(EffectTarget.IterationEntity, GameObjectFilter.Creature.youControl()),
            )))
            toLibraryBottom(rest, order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Denman Rooke"
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2bf63241-9091-42f5-b997-9ce5aa3484f1.jpg?1783928889"
        ruling("2020-11-10", "An Aura put onto the battlefield this way doesn't target anything (so it could be attached to an opponent's permanent with hexproof, for example), but the Aura's enchant ability restricts what it can be attached to. If the Aura can't legally be attached to anything, you can't choose to put it onto the battlefield at all.")
    }
}
