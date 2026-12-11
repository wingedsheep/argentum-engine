package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Duct Crawler
 * {R}
 * Creature — Insect
 * 1/1
 * {1}{R}: Target creature can't block this creature this turn.
 *
 * Pairwise evasion — the target can still block other creatures — so this is [Effects.CantBlock]
 * with `attacker = EffectTarget.Self`, the same shape as Kozilek's Pathfinder.
 */
val DuctCrawler = card("Duct Crawler") {
    manaCost = "{R}"
    typeLine = "Creature — Insect"
    power = 1
    toughness = 1
    oracleText = "{1}{R}: Target creature can't block this creature this turn."

    activatedAbility {
        cost = Costs.Mana("{1}{R}")
        val t = target(TargetFilter.Creature)
        effect = Effects.CantBlock(target = t, attacker = EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "79"
        artist = "Stephen Daniele"
        flavorText = "\"The mountain's ducts will be like organ pipes, amplifying the glorious roar of the dying.\"\n—Stronghold architect, journal"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90af852f-57a2-4a00-82dc-7c0f23899361.jpg?1783946557"
    }
}
