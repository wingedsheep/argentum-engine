package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChaosShrinesBlackCrystal = card("Chaos Shrine's Black Crystal") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Artifact"
    oracleText = "Whenever a nontoken creature you control dies, exile it.\n" +
        "At the beginning of your upkeep, you may put a creature card exiled with Chaos Shrine's Black " +
        "Crystal onto the battlefield under your control with a finality counter on it."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().nontoken()).dies()
        effect = Effects.Move(EffectTarget.TriggeringEntity, Zone.EXILE, fromZone = Zone.GRAVEYARD, linkToSource = true)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val cards = gather(CardSource.FromLinkedExile())
            val chosen = chooseUpTo(1, cards, filter = GameObjectFilter.Creature, prompt = "Return a creature with a finality counter")
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD), addCounterType = CounterType.FINALITY)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "445"
        artist = "David Rapoza"
        imageUri = "https://cards.scryfall.io/normal/front/4/1/417d0d15-4c90-45dc-86f8-4c17fc2dd3f4.jpg?1783904656"
        ruling("2025-10-02", "Finality counters aren't keyword counters, and a finality counter doesn't give any abilities to the permanent it's on. If that permanent loses its abilities and then would go to a graveyard, it will still be exiled instead.")
        ruling("2025-10-02", "Multiple finality counters on a single permanent are redundant.")
        ruling("2025-10-02", "Finality counters don't stop permanents from going to zones other than the graveyard from the battlefield. For example, if a permanent with a finality counter on it would be put into its owner's hand from the battlefield, it does so normally.")
        ruling("2025-10-02", "Finality counters work on any permanent, not only creatures. If a permanent with a finality counter on it would be put into a graveyard from the battlefield, exile it instead.")
    }
}
