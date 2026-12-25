package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.jobSelect
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.GrantSubtype
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ReapersScythe = card("Reaper's Scythe") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Artifact — Equipment"
    oracleText = "Job select\n" +
        "At the beginning of your end step, put a soul counter on this Equipment for each player who lost " +
        "life this turn.\n" +
        "Equipped creature gets +1/+1 for each soul counter on this Equipment and is an Assassin in " +
        "addition to its other types.\n" +
        "Death Sickle — Equip {2}"

    jobSelect()

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.AddDynamicCounters(
            CounterType.SOUL, DynamicAmounts.countPlayersWith(Player.Each, Conditions.PlayerLostLifeThisTurn(Player.Candidate)), EffectTarget.Self
        )
    }

    staticAbility {
        ability = GrantDynamicStats(
            GroupFilter.attachedCreature(), DynamicAmounts.countersOnSelf(CounterType.SOUL), DynamicAmounts.countersOnSelf(CounterType.SOUL)
        )
    }

    staticAbility {
        ability = GrantSubtype("Assassin", GroupFilter.attachedCreature())
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "Colin Boyer"
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e1e53ff2-c321-4fc8-b4d7-eb253d670c5b.jpg?1783906360"
        ruling("2025-06-06", "If the Hero token is destroyed, the Equipment stays on the battlefield.")
        ruling("2025-06-06", "If the job select ability causes two Hero tokens to be created (due to an effect such as that of Doubling Season), the Equipment becomes attached to only one of them.")
        ruling("2025-06-06", "The Hero token enters as a 1/1 creature, then the Equipment becomes attached to it. Abilities that trigger when a creature enters the battlefield see that a 1/1 creature entered the battlefield.")
        ruling("2025-06-06", "You may pay the Equipment's equip cost as normal to move it from the Hero token to another creature you control.")
    }
}
