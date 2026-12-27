package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.entwine
import com.wingedsheep.sdk.dsl.entwineModal
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShrivelingRot = card("Shriveling Rot") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Until end of turn, whenever a creature is dealt damage, destroy it.\n" +
        "• Until end of turn, whenever a creature dies, that creature's controller loses life equal to its " +
        "toughness.\n" +
        "Entwine {2}{B} (Choose both if you pay the entwine cost.)"

    entwine("{2}{B}")

    spell {
        entwineModal {
            mode("Until end of turn, whenever a creature is dealt damage, destroy it") {
                effect = Effects.CreateGlobalTriggeredAbility(
                    duration = Duration.EndOfTurn,
                    ability = TriggeredAbility.create(
                        trigger = Triggers.a(GameObjectFilter.Creature).isDealtDamage(),
                        effect = Effects.Destroy(EffectTarget.TriggeringEntity)
                    )
                )
            }
            mode("Until end of turn, whenever a creature dies, its controller loses life equal to its toughness") {
                effect = Effects.CreateGlobalTriggeredAbility(
                    duration = Duration.EndOfTurn,
                    ability = TriggeredAbility.create(
                        trigger = Triggers.a(GameObjectFilter.Creature).dies(),
                        effect = Effects.LoseLife(
                            DynamicAmounts.triggeringToughness(),
                            EffectTarget.PlayerRef(Player.TriggeringPlayer)
                        )
                    )
                )
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "54"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/25c255d5-9246-4a93-8750-0da8871fb12d.jpg?1783944441"
    }
}
