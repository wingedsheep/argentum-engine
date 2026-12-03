package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val YawgmothsWill = card("Yawgmoth's Will") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Until end of turn, you may play lands and cast spells from your graveyard.\n" +
        "If a card would be put into your graveyard from anywhere this turn, exile that card instead."

    spell {
        effect = Effects.GrantStaticAbility(
            ability = MayCastFromGraveyard(filter = GameObjectFilter.Any, playsLands = true),
            target = EffectTarget.Controller,
            duration = Duration.EndOfTurn,
        ) then
            Effects.GrantReplacementEffect(
                replacement = RedirectZoneChange(
                    newDestination = Zone.EXILE,
                    appliesTo = EventPattern.ZoneChangeEvent(
                        filter = GameObjectFilter(controllerPredicate = ControllerPredicate.OwnedByYou).nontoken(),
                        to = Zone.GRAVEYARD,
                    ),
                ),
                target = EffectTarget.Self,
                duration = Duration.EndOfTurn,
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "171"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d3e3c3a-d351-4d91-8884-312d4b6f540d.jpg?1783946334"
        ruling("2004-10-04", "The second ability creates a replacement effect. It applies to both costs and effects.")
        ruling(
            "2004-10-04",
            "If you play a card using Yawgmoth's Will and something triggers only when \"cast from your hand\", " +
                "that something will not trigger. Such things trigger based on where the card came from."
        )
        ruling("2004-10-04", "It will exile itself since it goes to the graveyard after its effect starts.")
    }
}
