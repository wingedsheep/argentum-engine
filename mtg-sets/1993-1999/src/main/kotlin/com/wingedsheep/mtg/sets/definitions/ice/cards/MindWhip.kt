package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val MindWhip = card("Mind Whip") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "At the beginning of the upkeep of enchanted creature's controller, that player may pay {3}. If " +
        "they don't, this Aura deals 2 damage to that player and you tap that creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.beginningOf(Step.UPKEEP)
        val player = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{3}"),
            player = player,
            suffer = Effects.DealDamage(2, player) then Effects.Tap(EffectTarget.EnchantedCreature)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "149"
        artist = "Drew Tucker"
        flavorText = "\"A mind in agony is a sparrow without wings.\"\n—Lim-Dûl, the Necromancer"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3f3ff5fb-4126-4a18-b540-2beaae382e59.jpg?1783947498"
    }
}
