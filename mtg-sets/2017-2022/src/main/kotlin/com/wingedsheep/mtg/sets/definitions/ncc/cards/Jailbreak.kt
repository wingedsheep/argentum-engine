package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Jailbreak = card("Jailbreak") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Return target permanent card in an opponent's graveyard to the battlefield under their control. " +
        "When that permanent enters, return up to one target permanent card with equal or lesser mana " +
        "value from your graveyard to the battlefield."

    spell {
        val t = target(TargetFilter(GameObjectFilter.Permanent.ownedByOpponent(), zone = Zone.GRAVEYARD))
        effect = Effects.ReflexiveTrigger(
            action = Effects.PutOntoBattlefieldFromGraveyard(t),
            optional = false
        ) {
            val ours = target(
                TargetFilter(GameObjectFilter.Permanent.ownedByYou().manaValueAtMostEntity(t), zone = Zone.GRAVEYARD),
                optional = true
            )
            effect = Effects.PutOntoBattlefieldFromGraveyard(ours)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "Tatiana Kirgetova"
        flavorText = "Obscura spies rarely stay locked up long enough to make it to trial."
        imageUri = "https://cards.scryfall.io/normal/front/5/8/5884d98e-3e02-48ae-9904-4ebbf1e90f6d.jpg?1783923374"
        ruling("2022-04-29", "You don't choose a target from your own graveyard until after the permanent card from your opponent's graveyard has entered the battlefield. If that card doesn't enter the battlefield for some reason, you will not be able to target and return a card from your own graveyard.")
    }
}
