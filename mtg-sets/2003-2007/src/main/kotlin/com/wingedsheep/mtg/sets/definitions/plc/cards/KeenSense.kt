package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Keen Sense — Planar Chaos #152
 * {G} · Enchantment — Aura · Uncommon
 *
 * Enchant creature
 * Whenever enchanted creature deals damage to an opponent, you may draw a card.
 *
 * The green Planar Chaos counterpart of Curiosity (Exodus), scripted the same way: the
 * attached-damage trigger fires once per damage event to one of the Aura controller's opponents,
 * combat or not, however much damage was dealt.
 */
val KeenSense = card("Keen Sense") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Whenever enchanted creature deals damage to an opponent, you may draw a card."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.dealsDamage(Recipient.Opponent)
        effect = Effects.May(Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "152"
        artist = "Jim Nelson"
        flavorText = "Crovax sensed that Mirri wasn't ready for the curse taking hold of her. Weeping in his heart, he fled."
        imageUri = "https://cards.scryfall.io/normal/front/4/1/4197d992-f868-44dd-85f7-598b22e208f3.jpg?1783943135"
        ruling("2018-03-16", "You draw one card each time the enchanted creature deals damage to an opponent, no matter how much damage it deals or whether it was dealt in combat.")
        ruling("2018-03-16", "If this Aura enchants an opponent's creature, you won't draw a card when that creature damages you. The creature has to deal damage to one of your opponents for the ability to trigger.")
    }
}
