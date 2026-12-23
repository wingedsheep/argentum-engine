package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetObject

val CastingOfBones = card("Casting of Bones") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When enchanted creature dies, draw three cards, then discard one of them."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.Pipeline {
            val before = gather(CardSource.FromZone(Zone.HAND, Player.You))
            run(Effects.DrawCards(3))
            val hand = gather(CardSource.FromZone(Zone.HAND, Player.You))
            val drawn = exclude(hand, before)
            discard(chooseExactly(1, from = drawn, prompt = "Choose a card you drew to discard"))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "44a"
        artist = "Anson Maddocks"
        flavorText = "\"Whether whole or not, still we serve Lim-Dûl's wishes.\"\n—Chaeska, Keeper of Tresserhorn"
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e823c295-b66e-41c3-bd77-1a13f95e69c3.jpg?1783947189"
    }
}
