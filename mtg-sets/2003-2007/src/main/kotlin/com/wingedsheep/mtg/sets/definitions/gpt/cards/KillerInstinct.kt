package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource

val KillerInstinct = card("Killer Instinct") {
    manaCost = "{4}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, reveal the top card of your library. If it's a creature card, put it onto the battlefield. That creature gains haste until end of turn. Sacrifice it at the beginning of the next end step."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1))
            reveal(top, fromZone = Zone.LIBRARY)
            val creatures = moveTracked(filter(top, GameObjectFilter.Creature), CardDestination.ToZone(Zone.BATTLEFIELD))
            ifNotEmpty(creatures) {
                run(Effects.GrantKeyword(Keyword.HASTE, creatures.asTarget))
                run(Effects.CreateDelayedTrigger(
                    step = Step.END,
                    carry = listOf(creatures),
                    effect = Effects.SacrificeTarget(creatures.asTarget)
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "120"
        artist = "Christopher Moeller"
        flavorText = "\"Take the bridge, men! Victory! Victory is ou— Retreat! RETREAT!\""
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c808a8ec-895c-4777-9e11-e83ce34eddef.jpg"
        ruling("2006-02-01", "If the top card of your library isn't a creature card, it remains on top of your library. You won't have to sacrifice it at end of turn.")
    }
}
