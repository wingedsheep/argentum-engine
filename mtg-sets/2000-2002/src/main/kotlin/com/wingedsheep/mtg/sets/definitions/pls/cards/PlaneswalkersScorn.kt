package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PlaneswalkersScorn = card("Planeswalker's Scorn") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "{3}{B}: Target opponent reveals a card at random from their hand. Target creature gets -X/-X " +
        "until end of turn, where X is the revealed card's mana value. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Mana("{3}{B}")
        timing = TimingRule.SorcerySpeed
        val opponent = target(Targets.Opponent)
        val creature = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, opponent.asPlayer)
            val revealed = chooseRandom(1, from = hand)
            reveal(revealed)
            ifNotEmpty(revealed) {
                val penalty = DynamicAmounts.fixed(0) - DynamicAmounts.manaValueSumOf(revealed)
                run(Effects.ModifyStats(penalty, penalty, creature))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "52"
        artist = "Glen Angus"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8ed08376-836f-4313-83d0-481895ead9da.jpg?1783945619"
        ruling("2004-10-04", "If the opponent has no cards in hand, then X is zero.")
    }
}
