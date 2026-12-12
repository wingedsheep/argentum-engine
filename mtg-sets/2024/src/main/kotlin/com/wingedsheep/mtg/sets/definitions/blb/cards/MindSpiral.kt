package com.wingedsheep.mtg.sets.definitions.blb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.giftEffect
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GiftKind
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

/**
 * Mind Spiral
 * {4}{U}
 * Sorcery
 *
 * Gift a tapped Fish (You may promise an opponent a gift as you cast this spell.
 * If you do, they create a tapped 1/1 blue Fish creature token before its other effects.)
 *
 * Target player draws three cards. If the gift was promised, tap target creature
 * an opponent controls and put a stun counter on it.
 *
 * Gift is modeled as a modal choice. Mode 1 = no gift (1 target: player),
 * Mode 2 = gift (2 targets: player + creature opponent controls, both chosen at cast time).
 */
val MindSpiral = card("Mind Spiral") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Gift a tapped Fish (You may promise an opponent a gift as you cast this spell. If you do, they create a tapped 1/1 blue Fish creature token before its other effects.)\nTarget player draws three cards. If the gift was promised, tap target creature an opponent controls and put a stun counter on it."

    spell {
        effect = Patterns.Mechanic.giftSpell(
            // Mode 1: No gift — target player draws 3
            mode("Don't promise a gift — target player draws three cards") {
                val player = target(TargetPlayer(descriptionOverride = "target player to draw three cards"))
                effect = Effects.DrawCards(3, player)
            },
            // Mode 2: Gift a tapped Fish — opponent gets Fish token, target player draws 3,
            // tap target creature opponent controls and put a stun counter on it
            mode("Promise a gift — opponent creates a tapped 1/1 blue Fish token, target player draws three cards, tap target creature an opponent controls and put a stun counter on it") {
                val player = target(TargetPlayer(descriptionOverride = "target player to draw three cards"))
                val creatureOpponentControls = target(TargetFilter.CreatureOpponentControls)
                effect = giftEffect(GiftKind.TAPPED_FISH) then
                    Effects.DrawCards(3, player) then
                    Effects.Tap(creatureOpponentControls) then
                    Effects.AddCounters(CounterType.STUN, 1, creatureOpponentControls) then
                    Effects.GiftGiven()
            }
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "59"
        artist = "Filip Burburan"
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e24fe6a-607b-49b8-9fca-cecb1e40de7f.jpg?1721426147"

        ruling("2024-07-26", "You may target a creature that is already tapped with Mind Spiral. If the target creature is already tapped as Mind Spiral resolves, you will still put a stun counter on it.")
        ruling("2024-07-26", "For instants and sorceries with gift, the gift is given to the appropriate opponent as part of the resolution of the spell. This happens before any of the spell's other effects would take place.")
    }
}
