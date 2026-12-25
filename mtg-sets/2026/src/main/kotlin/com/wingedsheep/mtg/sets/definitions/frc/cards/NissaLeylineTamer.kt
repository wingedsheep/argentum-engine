package com.wingedsheep.mtg.sets.definitions.frc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.IncrementAbilityResolutionCountEffect

val NissaLeylineTamer = card("Nissa, Leyline Tamer") {
    manaCost = "{3}{W}{U}{B}{R}"
    colorIdentity = "WUBR"
    typeLine = "Legendary Creature — Elf Wizard"
    power = 5
    toughness = 5
    oracleText = "Deathtouch, vigilance\n" +
        "Landfall — Whenever a land you control enters, draw a card. Then if this is the first time this " +
        "ability has resolved this turn, reveal cards from the top of your library until you reveal a " +
        "creature card. Put that card onto the battlefield and the rest on the bottom of your library in a " +
        "random order."

    keywords(Keyword.DEATHTOUCH, Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        effect = IncrementAbilityResolutionCountEffect then Effects.DrawCards(1) then
            Effects.If(
                Conditions.SourceAbilityResolvedNTimes(1),
                Effects.Pipeline {
                    val (hit, revealed) = gatherUntilMatch(GameObjectFilter.Creature)
                    reveal(revealed)
                    move(hit, CardDestination.ToZone(Zone.BATTLEFIELD))
                    toLibraryBottom(exclude(revealed, hit), order = CardOrder.Random)
                }
            )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Justyna Dura"
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e969d1f3-9595-498b-81cb-6cf4df2cad5d.jpg?1789644323"
    }
}
