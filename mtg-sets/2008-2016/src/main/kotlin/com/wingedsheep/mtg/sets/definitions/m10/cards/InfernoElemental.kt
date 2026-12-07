package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Inferno Elemental
 * {4}{R}{R}
 * Creature — Elemental
 * 4/4
 * Whenever this creature blocks or becomes blocked by a creature, this creature deals 3 damage to
 * that creature.
 *
 * Same shape as Ashmouth Hound: one trigger per blocking/blocked creature, damage aimed at the
 * triggering entity.
 */
val InfernoElemental = card("Inferno Elemental") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    oracleText = "Whenever this creature blocks or becomes blocked by a creature, this creature deals 3 damage " +
        "to that creature."
    power = 4
    toughness = 4

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked(GameObjectFilter.Creature)
        effect = Effects.DealDamage(3, EffectTarget.TriggeringEntity)
        description = "Whenever this creature blocks or becomes blocked by a creature, this creature deals 3 " +
            "damage to that creature."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "142"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "\"Those who wish to invade our monastery, please take it up with my servant.\"\n" +
            "—Chandra Nalaar"
        imageUri =
            "https://cards.scryfall.io/normal/front/5/3/53f05a58-a801-483a-8648-8685a4eaa773.jpg?1783942372"
        ruling(
            "2009-10-01",
            "Inferno Elemental's ability will trigger for each creature it blocks or becomes blocked by.",
        )
        ruling(
            "2009-10-01",
            "The 3 damage that Inferno Elemental deals as a result of its ability is not combat damage. " +
                "Inferno Elemental will still deal its combat damage as normal (unless all the creatures that " +
                "blocked or were blocked by it have left the battlefield by the time the combat damage step begins).",
        )
    }
}
