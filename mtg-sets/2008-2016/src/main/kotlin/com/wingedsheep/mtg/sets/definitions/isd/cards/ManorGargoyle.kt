package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Manor Gargoyle — Innistrad #228
 * {5} · Artifact Creature — Gargoyle 4/4
 *
 * Defender
 * This creature has indestructible as long as it has defender.
 * {1}: Until end of turn, this creature loses defender and gains flying.
 *
 * The indestructible grant's condition reads defender, so it depends on the activation's
 * same-layer removal of defender and is re-checked after it: once the ability resolves, the
 * Gargoyle is a 4/4 flier that can be destroyed until end of turn.
 */
val ManorGargoyle = card("Manor Gargoyle") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Gargoyle"
    power = 4
    toughness = 4
    oracleText = "Defender\nThis creature has indestructible as long as it has defender.\n" +
        "{1}: Until end of turn, this creature loses defender and gains flying."

    keywords(Keyword.DEFENDER)

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.INDESTRUCTIBLE, Filters.Self),
            condition = Conditions.SourceHasKeyword(Keyword.DEFENDER),
        )
    }

    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Effects.RemoveKeyword(Keyword.DEFENDER, EffectTarget.Self, Duration.EndOfTurn) then
            Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self, Duration.EndOfTurn)
        description = "{1}: Until end of turn, this creature loses defender and gains flying."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "228"
        artist = "Matt Stewart"
        flavorText = "Nothing could break it but the fall."
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6bb40965-9096-4a19-b71d-4da2a5b36baa.jpg?1783940900"
        ruling(
            "2013-07-01",
            "Lethal damage dealt to Manor Gargoyle while it has indestructible will stay marked on it that turn. " +
                "If Manor Gargoyle loses indestructible after having been dealt lethal damage earlier in the turn, " +
                "it will be destroyed."
        )
    }
}
