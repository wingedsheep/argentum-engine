package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val PackAttack = card("Pack Attack") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Attacking creatures get +X/+0 until end of turn, where X is the number of players being attacked.\n" +
        "Draw a card."

    spell {
        effect = Patterns.Group.modifyStatsForAll(DynamicAmounts.playerCount(Player.EachAttackedPlayer), DynamicAmounts.fixed(0), GroupFilter(GameObjectFilter.Creature.attacking())) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "190"
        artist = "Andrea Radeck"
        flavorText = "Kobold tactics rarely account for little things like diplomacy, mercy, or surrender."
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e2ef30c5-a6a6-4cd9-805f-dc6f66f28997.jpg?1783922732"
    }
}
