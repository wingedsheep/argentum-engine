package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SandSquid = card("Sand Squid") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Squid Beast"
    power = 2
    toughness = 2
    oracleText = "Islandwalk (This creature can't be blocked as long as defending player controls an Island.)\n" +
        "You may choose not to untap this creature during your untap step.\n" +
        "{T}: Tap target creature. That creature doesn't untap during its controller's untap step for as " +
        "long as this creature remains tapped."

    keywords(Keyword.ISLANDWALK)

    flags(AbilityFlag.MAY_NOT_UNTAP)

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature)
        effect = Effects.Tap(t) then
            Effects.GrantKeyword(AbilityFlag.DOESNT_UNTAP, t, Duration.WhileSourceTapped("Sand Squid"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "96"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4efd7ce9-b920-409d-a4d2-a07fff280712.jpg?1783945962"
    }
}
