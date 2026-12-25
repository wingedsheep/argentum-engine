package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * The source filter is [GameObjectFilter.Noncreature], not `NoncreaturePermanent`: instants, sorceries
 * and noncreature cards in other zones are sources too. Damage one source deals to several recipients
 * at once is a single trigger for the total.
 */
val Tamanoa = card("Tamanoa") {
    manaCost = "{R}{G}{W}"
    colorIdentity = "RGW"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 4
    oracleText = "Whenever a noncreature source you control deals damage, you gain that much life."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Noncreature.youControl()).dealsDamage()
        effect = Effects.GainLife(DynamicAmounts.triggerDamageAmount())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "132"
        artist = "rk post"
        flavorText = "When Freyalise spoke the World Spell, the tamanoa rose to bring a new morning to Terisiare."
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d32955b-cbf6-429b-9513-17ca75d4ec2c.jpg?1783943322"
        ruling("2006-07-15", "A noncreature source is a source that doesn’t have the type creature. If a creature card that’s not on the battlefield deals damage (for example, a cycled Gempalm Incinerator), Tamanoa’s ability won’t trigger.")
        ruling("2006-07-15", "Tamanoa’s ability triggers no matter who the recipient of the damage is: another player, a creature, or even you. If a noncreature source you control deals damage to you that drops your life total to 0 or less, you’ll lose the game before Tamanoa’s ability can resolve.")
    }
}
