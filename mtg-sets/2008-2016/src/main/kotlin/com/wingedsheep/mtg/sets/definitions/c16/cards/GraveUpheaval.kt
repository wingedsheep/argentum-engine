package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GraveUpheaval = card("Grave Upheaval") {
    manaCost = "{4}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Sorcery"
    oracleText = "Put target creature card from a graveyard onto the battlefield under your control. It gains haste.\n" +
        "Basic landcycling {2} ({2}, Discard this card: Search your library for a basic land card, reveal " +
        "it, put it into your hand, then shuffle.)"

    spell {
        val t = target(TargetFilter.CreatureInGraveyard)
        effect = Effects.Move(t, Zone.BATTLEFIELD, controllerOverride = EffectTarget.Controller) then
            Effects.GrantKeyword(Keyword.HASTE, t, Duration.Permanent)
    }

    keywordAbility(KeywordAbility.basicLandcycling("{2}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "31"
        artist = "Vincent Proce"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/32b25bb5-723d-4af0-8661-60178f00f92b.jpg?1783937085"
    }
}
