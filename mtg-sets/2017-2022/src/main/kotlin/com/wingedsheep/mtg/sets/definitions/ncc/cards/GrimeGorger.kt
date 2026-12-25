package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.SelectionRestriction
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GrimeGorger = card("Grime Gorger") {
    manaCost = "{2}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Creature — Horror"
    power = 3
    toughness = 3
    oracleText = "Menace\n" +
        "Whenever this creature attacks, exile up to one card of each card type from defending player's " +
        "graveyard. Put a +1/+1 counter on this creature for each card exiled this way."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val graveyard = gather(Zone.GRAVEYARD, Player.DefendingPlayer)
            val cards = chooseAnyNumber(
                graveyard, prompt = "Choose up to one card of each card type to exile",
                restrictions = listOf(SelectionRestriction.OnePerCardType)
            )
            val exiled = moveTracked(cards, CardDestination.ToZone(Zone.EXILE))
            run(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, exiled.count, EffectTarget.Self))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "72"
        artist = "Uriah Voth"
        flavorText = "Sometimes the trash throws you out."
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f22f9db1-1cc6-4fad-8e5f-fdb1e6872402.jpg?1783923352"
        ruling("2022-04-29", "The card types that might appear in a player's graveyard are artifact, battle, creature, enchantment, instant, kindred, land, planeswalker, and sorcery. Supertypes (such as legendary and basic) and subtypes (such as Human and Equipment) are not card types.")
    }
}
