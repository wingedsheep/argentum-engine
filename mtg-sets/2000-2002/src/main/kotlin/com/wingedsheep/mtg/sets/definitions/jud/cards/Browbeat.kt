package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Browbeat — Judgment #82
 * {2}{R} · Sorcery
 *
 * Any player may have Browbeat deal 5 damage to them. If no one does, target player draws three cards.
 *
 * "Any player" includes the caster, so everyone is asked in turn order starting with the active
 * player, and a player who says yes doesn't take the option away from the rest. The answers are
 * collected before any damage is dealt. "If no one does" reads the recorded answers, not the damage
 * dealt, so prevented damage still stops the draw.
 */
val Browbeat = card("Browbeat") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Any player may have Browbeat deal 5 damage to them. If no one does, target player draws three " +
        "cards."

    spell {
        val drawer = target(Targets.Player)
        effect = Effects.Pipeline {
            val accepted = collectFrom(Player.ActivePlayerFirst) {
                runCollecting({ record ->
                    Effects.May(
                        record,
                        prompt = "Have Browbeat deal 5 damage to you? If no one does, the targeted player draws three cards.",
                    )
                }) { storePlayer() }
            }
            run(
                Effects.ForEachPlayer(
                    accepted.asPlayers,
                    Effects.DealDamage(5, EffectTarget.Controller, damageSource = EffectTarget.Self),
                )
            )
            run(
                Effects.If(
                    Conditions.Not(Conditions.CollectionContainsMatch(accepted)),
                    Effects.DrawCards(3, drawer),
                )
            )
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "82"
        artist = "Mark Tedin"
        flavorText = "\"Even the threat of power has power.\"\n" +
            "—Jeska, warrior adept"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/74f20068-f225-4055-be7a-5c4a18e33b0b.jpg?1783945119"
    }
}
