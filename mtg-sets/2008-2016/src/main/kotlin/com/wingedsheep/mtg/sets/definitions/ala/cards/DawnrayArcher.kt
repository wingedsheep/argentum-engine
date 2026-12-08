package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Dawnray Archer — Shards of Alara #39 (canonical printing)
 * {2}{U} · Creature — Human Archer · 1/1
 *
 * Exalted
 * {W}, {T}: This creature deals 1 damage to target attacking or blocking creature.
 */
val DawnrayArcher = card("Dawnray Archer") {
    manaCost = "{2}{U}"
    colorIdentity = "UW"
    typeLine = "Creature — Human Archer"
    oracleText = "Exalted (Whenever a creature you control attacks alone, that creature gets +1/+1 until end of turn.)\n" +
        "{W}, {T}: This creature deals 1 damage to target attacking or blocking creature."
    power = 1
    toughness = 1

    keywords(Keyword.EXALTED)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        val t = target(TargetFilter.AttackingOrBlockingCreature)
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "39"
        artist = "Dan Dos Santos"
        flavorText = "Their shots are fired most often as signals—or at those who didn't get the message."
        imageUri = "https://cards.scryfall.io/normal/front/8/6/86c1ff65-8ad5-42e0-9e4c-1caf83ab86e0.jpg?1783942575"
    }
}
