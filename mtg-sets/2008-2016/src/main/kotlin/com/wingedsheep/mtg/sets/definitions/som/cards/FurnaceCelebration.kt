package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Furnace Celebration
 * {1}{R}{R}
 * Enchantment
 * Whenever you sacrifice another permanent, you may pay {2}. If you do, this enchantment deals
 * 2 damage to any target.
 */
val FurnaceCelebration = card("Furnace Celebration") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever you sacrifice another permanent, you may pay {2}. If you do, this enchantment deals 2 damage to any target."

    triggeredAbility {
        trigger = Triggers.you.sacrificesAnother(GameObjectFilter.Permanent)
        val t = target(Targets.Any)
        effect = Effects.MayPay(ManaCost.parse("{2}"), Effects.DealDamage(2, t))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "90"
        artist = "Svetlin Velinov"
        flavorText = "Reduce. Reuse. Wreak havoc."
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a21fa7cb-a8ac-4312-80d4-82ee87650a55.jpg?1783941725"
    }
}
