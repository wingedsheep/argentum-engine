package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VincentVengefulAtoner = card("Vincent, Vengeful Atoner") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Assassin"
    power = 3
    toughness = 3
    oracleText = "Menace\n" +
        "Whenever one or more creatures you control deal combat damage to a player, put a +1/+1 counter on " +
        "Vincent.\n" +
        "Chaos — Whenever Vincent deals combat damage to an opponent, it deals that much damage to each " +
        "other opponent if Vincent's power is 7 or greater."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature.youControl()).dealCombatDamageToAPlayer()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.Opponent)
        effect = Effects.If(Conditions.SourceMatches(GameObjectFilter.Creature.powerAtLeast(7)), Effects.Pipeline {
            val others = collectFrom(Player.EachOpponent) {
                storePlayer(onlyIf = Conditions.Not(Conditions.PlayerIs(Player.You, Player.TriggeringPlayer)))
            }
            run(Effects.DealDamage(DynamicAmounts.triggerDamageAmount(), EffectTarget.PlayerRef(others.asPlayers)))
        })
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "64"
        artist = "Lius Lasahido"
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e53d0b2-eeb0-4d54-86e5-723e05aaf6da.jpg?1783906353"
        ruling("2025-06-06", "Vincent's last ability doesn't care what Vincent's power is when it deals combat damage to an opponent; it only matters what its power is when the ability resolves. For example, if Vincent's power was 7 when it dealt combat damage to an opponent but is reduced to 6 just before its last ability resolves, it won't deal any additional damage when the last ability resolves.")
        ruling("2025-06-06", "If Vincent isn't on the battlefield when its last ability resolves, use its power as it last existed on the battlefield to determine whether it deals damage to each other opponent.")
        ruling("2025-06-06", "The damage dealt by Vincent as a result of its last ability is not combat damage and therefore doesn't cause the ability to trigger again.")
    }
}
