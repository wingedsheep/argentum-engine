package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

val NextOfKin = card("Next of Kin") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When enchanted creature dies, you may put a creature card you own with lesser mana value from " +
        "your hand or from the command zone onto the battlefield. If you do, return this card to the " +
        "battlefield attached to that creature at the beginning of the next end step."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.Pipeline {
            val candidates = gather(CardSource.FromMultipleZones(
                listOf(Zone.HAND, Zone.COMMAND), Player.You,
                GameObjectFilter.Creature.ownedByYou().compareNumericProperty(
                    CardNumericProperty.MANA_VALUE, ComparisonOperator.LT, DynamicAmounts.triggeringManaValue()
                )
            ))
            val chosen = chooseUpTo(1, candidates, prompt = "Choose a creature with lesser mana value")
            val entered = moveTracked(chosen, CardDestination.ToZone(Zone.BATTLEFIELD))
            ifNotEmpty(entered) {
                run(Effects.CreateDelayedTrigger(
                    step = Step.END,
                    effect = Effects.ReturnSelfToBattlefieldAttached(entered.asTarget),
                    carry = listOf(entered)
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "62"
        artist = "Andreas Zafiratos"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/51a4414b-3cab-463f-a2b5-e49104f251da.jpg?1783923356"
    }
}
