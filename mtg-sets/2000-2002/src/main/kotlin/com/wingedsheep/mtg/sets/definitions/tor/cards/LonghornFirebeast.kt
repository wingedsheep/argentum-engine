package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Longhorn Firebeast — Torment #103
 * {2}{R} · Creature — Elemental Ox Beast · 3/2
 *
 * When this creature enters, any opponent may have it deal 5 damage to them. If a player does,
 * sacrifice this creature.
 *
 * Every opponent chooses in turn order before any damage is dealt (CR 101.4). The sacrifice reads the
 * recorded choices, not the damage dealt, so prevented damage still costs you the creature
 * (CR 118.12). It stays outside the player loop because "you" sacrifice it: if another player has
 * taken control of it, nobody does (CR 701.21a).
 */
val LonghornFirebeast = card("Longhorn Firebeast") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Ox Beast"
    power = 3
    toughness = 2
    oracleText = "When this creature enters, any opponent may have it deal 5 damage to them. " +
        "If a player does, sacrifice this creature."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val accepted = collectFrom(Player.EachOpponent) {
                runCollecting({ record ->
                    Effects.May(
                        record,
                        prompt = "Have Longhorn Firebeast deal 5 damage to you? If you do, its controller " +
                            "sacrifices it.",
                    )
                }) { storePlayer() }
            }
            ifNotEmpty(accepted) {
                run(
                    Effects.ForEachPlayer(
                        accepted.asPlayers,
                        Effects.DealDamage(5, EffectTarget.Controller, damageSource = EffectTarget.Self),
                    )
                )
                run(SacrificeSelfEffect)
            }
        }
        description = "When this creature enters, any opponent may have it deal 5 damage to them. " +
            "If a player does, sacrifice this creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "103"
        artist = "Glen Angus"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf0dcf33-8d3f-429c-8ad8-a65d07d7c790.jpg?1783945147"
    }
}
