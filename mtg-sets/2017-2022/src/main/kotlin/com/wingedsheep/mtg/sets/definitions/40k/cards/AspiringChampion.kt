package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AspiringChampion = card("Aspiring Champion") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Astartes Warrior"
    power = 3
    toughness = 3
    oracleText = "Menace\n" +
        "Ruinous Ascension — When this creature deals combat damage to a player, sacrifice it. If you do, " +
        "reveal cards from the top of your library until you reveal a creature card. Put that card onto " +
        "the battlefield, then shuffle the rest into your library. If that creature is a Demon, it deals " +
        "damage equal to its power to each opponent."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.IfYouDo(
            Effects.SacrificeTarget(EffectTarget.Self),
            Effects.Pipeline {
                val (creature, revealed) = gatherUntilMatch(GameObjectFilter.Creature)
                reveal(revealed)
                move(creature, CardDestination.ToZone(Zone.BATTLEFIELD))
                run(Effects.ShuffleLibrary())
                ifNotEmpty(creature, GameObjectFilter.Creature.withSubtype("Demon")) {
                    run(Effects.DealDamage(
                        DynamicAmounts.powerOf(creature.asTarget), EffectTarget.PlayerRef(Player.EachOpponent),
                        damageSource = creature.asTarget
                    ))
                }
            },
            successCriterion = SuccessCriterion.PermanentsSacrificed
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "71★"
        artist = "Miguel Sacristan"
        imageUri = "https://cards.scryfall.io/normal/front/3/8/384818f8-bf89-4cf0-8343-c2fef316c409.jpg?1783920895"
        ruling("2022-10-07", "If you still control Aspiring Champion as its triggered ability resolves, you must sacrifice it. You can't choose not to sacrifice it.")
    }
}
