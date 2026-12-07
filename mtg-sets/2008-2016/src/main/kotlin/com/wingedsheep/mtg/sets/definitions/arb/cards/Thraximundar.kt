package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Thraximundar — Alara Reborn #113 (canonical printing)
 * {4}{U}{B}{R} · Legendary Creature — Zombie Assassin 6/6
 *
 * Haste
 * Whenever Thraximundar attacks, defending player sacrifices a creature of their choice.
 * Whenever a player sacrifices a creature, you may put a +1/+1 counter on Thraximundar.
 *
 * The attack trigger is the self-attacks edict the annihilator lowerings use (Ulamog's Crusher),
 * narrowed to a creature. The counter trigger is Mortician Beetle's per-creature
 * `Triggers.anyPlayer.sacrifices` shape, so it also sees the edict its own attack trigger forces
 * and any sacrifice paid as a cost.
 */
val Thraximundar = card("Thraximundar") {
    manaCost = "{4}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Zombie Assassin"
    power = 6
    toughness = 6
    oracleText = "Haste\n" +
        "Whenever Thraximundar attacks, defending player sacrifices a creature of their choice.\n" +
        "Whenever a player sacrifices a creature, you may put a +1/+1 counter on Thraximundar."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Sacrifice(
            GameObjectFilter.Creature,
            1,
            EffectTarget.PlayerRef(Player.DefendingPlayer)
        )
        description = "Whenever Thraximundar attacks, defending player sacrifices a creature of their choice."
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.sacrifices(GameObjectFilter.Creature)
        optional = true
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
        description = "Whenever a player sacrifices a creature, you may put a +1/+1 counter on Thraximundar."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "113"
        artist = "Raymond Swanland"
        flavorText = "His name means \"he who paints the earth red.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3c1a69e5-d099-4b13-8072-f341430f31a1.jpg?1783942417"
        ruling("2009-05-01", "Thraximundar's middle ability resolves during the declare attackers step. The defending player sacrifices a creature before it would get a chance to block.")
        ruling("2009-05-01", "Thraximundar's last ability triggers whenever any player (including you) sacrifices a creature for any reason. It doesn't trigger only when a creature is sacrificed due to its middle ability. Note that Thraximundar itself doesn't allow you to sacrifice any creatures.")
    }
}
