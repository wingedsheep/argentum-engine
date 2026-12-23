package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ErrantMinion = card("Errant Minion") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "At the beginning of the upkeep of enchanted creature's controller, that player may pay any amount " +
        "of mana. This Aura deals 2 damage to that player. Prevent X of that damage, where X is the amount " +
        "of mana that player paid this way."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.beginningOf(Step.UPKEEP)
        val thatPlayer = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        effect = Effects.MayPayX(
            then = Effects.PreventDamage(
                target = thatPlayer,
                sources = PreventionSourceFilter.Specific(EffectTarget.Self),
                amount = DynamicAmounts.xValue(),
                nextInstanceOnly = true
            ),
            decisionMaker = thatPlayer
        ) then Effects.DealDamage(2, thatPlayer)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "68"
        artist = "Harold McNeill"
        flavorText = "Abandon not your faith when others abandon you."
        imageUri = "https://cards.scryfall.io/normal/front/6/1/61648ddb-6efb-43d0-b2b1-418cc957854c.jpg?1783947515"
    }
}
