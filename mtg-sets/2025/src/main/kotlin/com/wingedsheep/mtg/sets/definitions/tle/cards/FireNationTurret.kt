package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FireNationTurret = card("Fire Nation Turret") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Artifact"
    oracleText = "At the beginning of combat on your turn, up to one target creature gets +2/+0 and gains " +
        "firebending 2 until end of turn.\n" +
        "{R}: Put a charge counter on this artifact.\n" +
        "Remove fifty charge counters from this artifact: It deals 50 damage to any target."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val t = target(TargetFilter.Creature, optional = true)
        effect = Effects.ModifyStats(2, 0, t) then
            Effects.GrantFirebending(2, t)
    }

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.CHARGE, 50)
        val t = target(Targets.Any)
        effect = Effects.DealDamage(50, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "64"
        artist = "Fahmi Fauzi"
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f25cc190-05e2-4aba-b214-46f687c07a10.jpg?1783904840"
        ruling("2025-10-02", "Mana from firebending abilities isn't lost until you leave combat and go to your second main phase. It can be used at any time during combat, even after combat damage has been dealt.")
        ruling("2025-10-02", "Firebending abilities aren't mana abilities. They use the stack and can be responded to.")
        ruling("2025-10-02", "Any other mana you add during combat will still be lost as normal when moving between steps of combat.")
        ruling("2025-10-02", "\"Firebending N\" is a keyword that represents the ability \"Whenever this creature attacks, add N {R}. Until end of combat, you don't lose this mana as steps end.\"")
        ruling("2025-10-02", "Multiple instances of firebending on the same creature trigger separately, each granting you the appropriate amount of mana.")
    }
}
