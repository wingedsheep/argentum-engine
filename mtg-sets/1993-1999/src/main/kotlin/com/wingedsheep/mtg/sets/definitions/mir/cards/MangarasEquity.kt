package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MangarasEquity = card("Mangara's Equity") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "As this enchantment enters, choose black or red.\n" +
        "At the beginning of your upkeep, sacrifice this enchantment unless you pay {1}{W}.\n" +
        "Whenever a creature of the chosen color deals damage to you or a white creature you control, this " +
        "enchantment deals that much damage to that creature."

    replacementEffect(
        EntersWithChoice(ChoiceType.COLOR, excludedColors = setOf(Color.WHITE, Color.BLUE, Color.GREEN))
    )

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.MayPay(
            cost = Effects.PayMana("{1}{W}"),
            then = Effects.Nothing,
            otherwise = Effects.SacrificeTarget(EffectTarget.Self)
        )
    }

    triggeredAbility {
        val whiteCreature = GameObjectFilter.Creature.youControl().withColor(Color.WHITE)
        trigger = Triggers.a(GameObjectFilter.Creature.sharingChosenColorWithSource()).dealsDamage(
            Recipient.AnyOf(listOf(Recipient.You, Recipient.Object(whiteCreature)))
        )
        effect = Effects.DealDamage(DynamicAmounts.triggerDamageAmount(), EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "26"
        artist = "Alan Rabinowitz"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d796153-3f7f-4d94-8ad4-5a4b2c8e09bb.jpg?1783947119"
    }
}
