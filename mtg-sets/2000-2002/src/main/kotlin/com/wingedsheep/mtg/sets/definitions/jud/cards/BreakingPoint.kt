package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BreakingPoint = card("Breaking Point") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Any player may have Breaking Point deal 6 damage to them. If no one does, destroy all creatures. Creatures destroyed this way can't be regenerated."

    spell {
        effect = Effects.Pipeline {
            val accepted = collectFrom(Player.ActivePlayerFirst) {
                runCollecting({ record ->
                    Effects.May(record, prompt = "Have Breaking Point deal 6 damage to you? Otherwise all creatures are destroyed.")
                }) { storePlayer() }
            }
            run(
                Effects.ForEachPlayer(
                    accepted.asPlayers,
                    Effects.DealDamage(6, EffectTarget.Controller, damageSource = EffectTarget.Self),
                )
            )
            run(
                Effects.If(
                    Conditions.Not(Conditions.CollectionContainsMatch(accepted)),
                    Effects.DestroyAll(GameObjectFilter.Creature, noRegenerate = true),
                )
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "81"
        artist = "Matthew D. Wilson"
        imageUri = "https://cards.scryfall.io/normal/front/7/6/765ec2c9-8ffe-488a-bebe-e5dd63825a8c.jpg"
    }
}
