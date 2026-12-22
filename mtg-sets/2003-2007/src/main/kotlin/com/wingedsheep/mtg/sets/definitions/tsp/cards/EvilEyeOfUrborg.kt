package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Evil Eye of Urborg — Time Spiral #107
 * {4}{B} · Creature — Eye · 6/3 · Uncommon
 *
 * Non-Eye creatures you control can't attack.
 * Whenever this creature becomes blocked by a creature, destroy that creature.
 *
 * The restriction covers this creature too if it stops being an Eye. The second ability triggers
 * once per blocking creature, with that blocker as the triggering entity.
 */
val EvilEyeOfUrborg = card("Evil Eye of Urborg") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Eye"
    power = 6
    toughness = 3
    oracleText = "Non-Eye creatures you control can't attack.\n" +
        "Whenever this creature becomes blocked by a creature, destroy that creature."

    staticAbility {
        ability = CantAttack(
            filter = GroupFilter(GameObjectFilter.Creature.youControl().notSubtype(Subtype("Eye")))
        )
    }

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked(by = GameObjectFilter.Creature)
        effect = Effects.Destroy(EffectTarget.TriggeringEntity)
        description = "Whenever this creature becomes blocked by a creature, destroy that creature."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "107"
        artist = "Clint Langley"
        flavorText = "\"Edahlis, what *is* that thing? We should have stayed in Yavimaya . . . .\"\n—Aznaph, greenseeker"
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fc17fe31-11f1-48e0-9b0d-7c7dcda417a6.jpg?1783943234"
    }
}
