package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SlowMotion = card("Slow Motion") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "At the beginning of the upkeep of enchanted creature's controller, that player sacrifices that " +
        "creature unless they pay {2}.\n" +
        "When this Aura is put into a graveyard from the battlefield, return it to its owner's hand."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{2}"),
            player = EffectTarget.PlayerRef(Player.TriggeringPlayer),
            suffer = Effects.If(
                Conditions.EntityMatches(
                    EffectTarget.TriggeringEntity,
                    GameObjectFilter.Permanent.controlledByTriggeringPlayer()
                ),
                then = Effects.SacrificeTarget(EffectTarget.TriggeringEntity, sacrificedByItsController = true)
            )
        )
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "42"
        artist = "Todd Lockwood"
        imageUri = "https://cards.scryfall.io/normal/front/2/8/2860a20d-e1bf-4e46-8c07-a858f616d5a5.jpg?1783946245"
        ruling("2004-10-04", "You choose whether to pay or not on resolution. If not, then you sacrifice the creature. You can choose to not pay if you no longer control the creature on resolution.")
    }
}
