package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ComposerOfSpring = card("Composer of Spring") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Satyr Bard"
    power = 1
    toughness = 3
    oracleText = "Constellation — Whenever an enchantment you control enters, you may put a land card from your " +
        "hand onto the battlefield tapped. If you control six or more enchantments, instead you may put a " +
        "creature or land card from your hand onto the battlefield tapped."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Enchantment.youControl()).enters()
        effect = Effects.If(
            condition = Conditions.YouControlAtLeast(6, GameObjectFilter.Enchantment),
            then = Effects.May(Patterns.Hand.putFromHand(filter = GameObjectFilter.CreatureOrLand, entersTapped = true)),
            otherwise = Effects.May(Patterns.Hand.putFromHand(filter = GameObjectFilter.Land, entersTapped = true))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "739"
        artist = "Gaboleps"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b57e06f8-e542-47d4-b527-7d8fc3dec38c.jpg?1783915480"
    }
}
