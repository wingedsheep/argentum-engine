package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val MyWealthWillBuryYou = card("My Wealth Will Bury You") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, create a number of Treasure tokens equal to the number of artifacts and enchantments your opponents control. If they control fewer than four artifacts and enchantments, create four Treasure tokens instead. (Treasure tokens are artifacts with \"{T}, Sacrifice this token: Add one mana of any color.\")"

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        val count = DynamicAmounts.battlefield(Player.EachOpponent, GameObjectFilter.ArtifactOrEnchantment).count()
        effect = Effects.CreateTreasure(DynamicAmounts.max(count, DynamicAmounts.fixed(4)))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "346"
        artist = "Valera Lutfullina"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a72d9f7d-9a07-4875-94c1-c4193ca46b75.jpg?1783909546"
    }
}
