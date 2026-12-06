package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Quest for the Gravelord
 * {B}
 * Enchantment
 * Whenever a creature dies, you may put a quest counter on this enchantment.
 * Remove three quest counters from this enchantment and sacrifice it: Create a 5/5 black Zombie
 * Giant creature token.
 */
val QuestForTheGravelord = card("Quest for the Gravelord") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature dies, you may put a quest counter on this enchantment.\n" +
        "Remove three quest counters from this enchantment and sacrifice it: Create a 5/5 black Zombie Giant creature token."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).dies()
        optional = true
        effect = Effects.AddCounters(CounterType.QUEST, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.RemoveCounterFromSelf(CounterType.QUEST, 3),
            Costs.SacrificeSelf,
        )
        effect = Effects.CreateToken(
            power = 5,
            toughness = 5,
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Zombie", "Giant"),
            imageUri = "https://cards.scryfall.io/normal/front/1/9/1999ff2f-5797-496e-9917-ad19507ecec9.jpg?1783942177"
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "108"
        artist = "Chris Rahn"
        imageUri = "https://cards.scryfall.io/normal/front/8/2/821b3d28-fe57-4d6a-a5d2-cc7cc44973d9.jpg?1783942149"
        ruling(
            "2009-10-01",
            "Quest for the Gravelord's first ability triggers regardless of who controlled the creature and whose graveyard it was put into.",
        )
    }
}
