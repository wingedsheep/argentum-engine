package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Fallen Ideal — Time Spiral #109
 * {2}{B}
 * Enchantment — Aura
 * Enchant creature
 * Enchanted creature has flying and "Sacrifice a creature: This creature gets +2/+1 until end of turn."
 * When this Aura is put into a graveyard from the battlefield, return it to its owner's hand.
 *
 * The granted ability belongs to the enchanted creature, so its controller activates it and
 * `EffectTarget.Self` is that creature. The cost isn't "another creature": the enchanted creature
 * can sacrifice itself, which wastes the bonus but sends the Aura back to its owner's hand through
 * the Rancor-style `Triggers.self.dies()` return.
 */
val FallenIdeal = card("Fallen Ideal") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has flying and \"Sacrifice a creature: This creature gets +2/+1 until end of turn.\"\n" +
        "When this Aura is put into a graveyard from the battlefield, return it to its owner's hand."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING)
    }

    staticAbility {
        ability = GrantActivatedAbility(
            ability = ActivatedAbility(
                id = AbilityId.next(),
                cost = Costs.Sacrifice(GameObjectFilter.Creature),
                effect = Effects.ModifyStats(2, 1, EffectTarget.Self)
            )
        )
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "109"
        artist = "Anson Maddocks"
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b2d24b0-f0d3-40f0-a51f-074f8e95e6af.jpg?1783943233"
        ruling(
            "2006-09-25",
            "The creature's controller (not Fallen Ideal's controller) can activate the \"sacrifice a creature\" ability."
        )
    }
}
