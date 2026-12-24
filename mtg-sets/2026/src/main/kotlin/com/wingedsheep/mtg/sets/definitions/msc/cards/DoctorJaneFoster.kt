package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DoctorJaneFoster = card("Doctor Jane Foster") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Doctor"
    power = 2
    toughness = 3
    oracleText = "Vigilance (Attacking doesn't cause this creature to tap.)\n" +
        "When Doctor Jane Foster enters, return target creature card with mana value 3 or less from your " +
        "graveyard to your hand. If you gained life this turn, return that card to the battlefield instead."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.Creature.ownedByYou().manaValueAtMost(3), zone = Zone.GRAVEYARD))
        effect = Effects.If(Conditions.YouGainedLifeThisTurn, Effects.PutOntoBattlefieldFromGraveyard(t),
            Effects.ReturnToHandFromGraveyard(t))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "757"
        artist = "Gintas Galvanauskas"
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cde387cc-d31b-4728-b49e-09eef49698fd.jpg?1785842465"
    }
}
