package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ScottyChiefEngineer = card("Scotty, Chief Engineer") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Artificer"
    power = 3
    toughness = 4
    oracleText = "Tap an untapped artifact you control: Target creature can't be blocked this turn."

    activatedAbility {
        cost = Costs.TapPermanents(1, GameObjectFilter.Artifact)
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "184"
        artist = "JB Casacop"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a09834eb-948d-41cf-b79d-f857df6fb853.jpg?1793187648"
        ruling("2026-10-07", "You can tap any untapped artifact you control to activate Scotty's ability, including one you haven't controlled continuously since the beginning of your most recent turn. If Scotty is somehow himself an artifact, you could even tap Scotty this way. Miracle worker, indeed.")
    }
}
