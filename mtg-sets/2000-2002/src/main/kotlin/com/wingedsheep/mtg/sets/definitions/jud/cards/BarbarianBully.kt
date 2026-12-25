package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BarbarianBully = card("Barbarian Bully") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Barbarian"
    power = 2
    toughness = 2
    oracleText = "Discard a card at random: This creature gets +2/+2 until end of turn unless a player has this creature deal 4 damage to them. Activate only once each turn."

    activatedAbility {
        cost = Costs.DiscardAtRandom(1)
        restrictions = listOf(ActivationRestriction.OncePerTurn)
        effect = Effects.Pipeline {
            val accepted = collectFrom(Player.ActivePlayerFirst) {
                runCollecting({ record ->
                    Effects.May(record, prompt = "Have Barbarian Bully deal 4 damage to you? Otherwise it gets +2/+2 this turn.")
                }) { storePlayer() }
            }
            run(
                Effects.ForEachPlayer(
                    accepted.asPlayers,
                    Effects.DealDamage(4, EffectTarget.Controller, damageSource = EffectTarget.Self),
                )
            )
            run(
                Effects.If(
                    Conditions.Not(Conditions.CollectionContainsMatch(accepted)),
                    Effects.ModifyStats(2, 2, EffectTarget.Self),
                )
            )
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "79"
        artist = "Mike Ploog"
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e38f0f9f-ad7b-48da-89f3-b3e5346a3b71.jpg"
    }
}
