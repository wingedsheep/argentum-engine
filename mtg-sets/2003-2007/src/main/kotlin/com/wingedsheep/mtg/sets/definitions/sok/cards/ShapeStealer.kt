package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShapeStealer = card("Shape Stealer") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shapeshifter Spirit"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature blocks or becomes blocked by a creature, this creature's base power and toughness become equal to that creature's power and toughness until end of turn."

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked(by = GameObjectFilter.Creature)
        effect = Effects.SetBasePowerAndToughness(
            DynamicAmounts.powerOf(EffectTarget.TriggeringEntity),
            DynamicAmounts.toughnessOf(EffectTarget.TriggeringEntity),
            EffectTarget.Self
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "55"
        artist = "Jim Nelson"
        flavorText = "\"Stand back. I know just what to do.\"\n—Kiki-Jiki, Mirror Breaker"
        imageUri = "https://cards.scryfall.io/normal/front/d/a/da2a4871-8bc3-4db0-9f9e-b2e96b90ebd5.jpg?1783944159"
        ruling("2005-06-01", "This ability triggers once for each creature blocked by or blocking Shape Stealer. If multiple creatures block it, Shape Stealer's power and toughness will change for each one in succession. The first trigger put on the stack will be the last to resolve, so that will set Shape Stealer's final power and toughness.")
        ruling("2005-06-01", "If the other creature has bushido, whether Shape Stealer gets the bushido bonus depends on whose turn it is. If Shape Stealer is blocking, it won't get the attacker's bushido bonus. If the Shape Stealer is being blocked, the bushido ability will resolve just before Shape Stealer determines what the creature's power and toughness are.")
        ruling("2005-06-01", "Once the ability resolves, changing the other creature's power or toughness doesn't affect Shape Stealer.")
        ruling("2005-06-01", "The other creature's power and toughness are determined as the triggered ability resolves.")
        ruling("2005-06-01", "If Shape Stealer's new toughness is less than any damage on Shape Stealer, Shape Stealer will be destroyed as a state-based action once the triggered ability resolves.")
    }
}
