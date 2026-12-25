package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SwindlersScheme = card("Swindler's Scheme") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever an opponent casts a spell from their hand, you may reveal the top card of your library. " +
        "If it shares a card type with that spell, counter that spell and that opponent may cast the " +
        "revealed card without paying its mana cost."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts(requires = setOf(SpellCastPredicate.CastFromZone(Zone.HAND)))
        effect = Effects.May(Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1), revealed = true)
            ifNotEmpty(top, GameObjectFilter.Any.sharingCardTypeWith(EffectTarget.TriggeringEntity)) {
                run(Effects.CounterTriggeringSpell())
                castOneForFree(top, caster = Chooser.TriggeringPlayer)
            }
        })
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "88"
        artist = "Anato Finnstark"
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dc7436c6-cd33-4324-bd1b-026a5d5c0007.jpg?1783923343"
        ruling("2022-04-29", "You don't get to look at the top card of your library before choosing whether to reveal it.")
    }
}
