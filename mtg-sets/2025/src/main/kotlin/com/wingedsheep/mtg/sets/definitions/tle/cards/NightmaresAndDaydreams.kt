package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NightmaresAndDaydreams = card("Nightmares and Daydreams") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after IV.)\n" +
        "I, II, III — Until your next turn, whenever you cast an instant or sorcery spell, target player " +
        "mills cards equal to that spell's mana value.\n" +
        "IV — Draw a card. If a graveyard has twenty or more cards in it, draw three cards instead."

    for (chapter in 1..3) {
        sagaChapter(chapter) {
            effect = Effects.CreateDelayedTrigger(
                trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery),
                expiry = DelayedTriggerExpiry.UntilControllersNextTurn
            ) {
                val player = target(Targets.Player)
                effect = Patterns.Library.mill(DynamicAmounts.manaValueOf(EffectTarget.TriggeringEntity), player)
            }
        }
    }

    sagaChapter(4) {
        effect = Effects.If(
            Conditions.CompareAmounts(
                DynamicAmounts.countPlayersWith(Player.Each, Conditions.CompareAmounts(
                    DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.Any), ComparisonOperator.GTE, 20
                )), ComparisonOperator.GT, 0
            ),
            Effects.DrawCards(3),
            Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "94"
        artist = "AKAGI"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c2e1d6d-e7c3-4dd4-b8e1-cd89c28afa3a.jpg?1783904828"
    }
}
