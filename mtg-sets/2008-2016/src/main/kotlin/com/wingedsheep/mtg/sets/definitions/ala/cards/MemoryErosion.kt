package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Memory Erosion
 * {1}{U}{U}
 * Enchantment
 *
 * Whenever an opponent casts a spell, that player mills two cards.
 *
 * "That player" is the caster, resolved as [Player.TriggeringPlayer] off the cast trigger
 * (same shape as Painful Quandary).
 */
val MemoryErosion = card("Memory Erosion") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever an opponent casts a spell, that player mills two cards."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts()
        effect = Patterns.Library.mill(2, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50"
        artist = "Howard Lyon"
        flavorText = "\"The Filigree Texts do not compel you to act in accordance with their precepts. " +
            "They only specify the consequences should you fail.\"\n—Lodus of the Ethersworn"
        imageUri = "https://cards.scryfall.io/normal/front/2/6/26fcee4c-58f4-43c6-832b-ca04ded704c7.jpg?1783942572"
    }
}
