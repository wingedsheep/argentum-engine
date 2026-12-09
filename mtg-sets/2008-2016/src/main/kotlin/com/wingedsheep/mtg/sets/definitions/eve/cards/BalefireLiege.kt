package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Balefire Liege
 * {2}{R/W}{R/W}{R/W}
 * Creature — Spirit Horror
 * 2/4
 * Other red creatures you control get +1/+1.
 * Other white creatures you control get +1/+1.
 * Whenever you cast a red spell, this creature deals 3 damage to target player or planeswalker.
 * Whenever you cast a white spell, you gain 3 life.
 */
val BalefireLiege = card("Balefire Liege") {
    manaCost = "{2}{R/W}{R/W}{R/W}"
    colorIdentity = "RW"
    typeLine = "Creature — Spirit Horror"
    power = 2
    toughness = 4
    oracleText = "Other red creatures you control get +1/+1.\n" +
        "Other white creatures you control get +1/+1.\n" +
        "Whenever you cast a red spell, this creature deals 3 damage to target player or planeswalker.\n" +
        "Whenever you cast a white spell, you gain 3 life."

    // Other red creatures you control get +1/+1.
    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(
                GameObjectFilter.Creature.withColor(Color.RED).youControl(),
                excludeSelf = true
            )
        )
    }

    // Other white creatures you control get +1/+1.
    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(
                GameObjectFilter.Creature.withColor(Color.WHITE).youControl(),
                excludeSelf = true
            )
        )
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.RED))
        val victim = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(3, victim)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.WHITE))
        effect = Effects.GainLife(3)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "132"
        artist = "Ralph Horsley"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d302fbd-d43c-47ff-920d-559c5a9028ee.jpg"
    }
}
