package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CaptainRexNebula = card("Captain Rex Nebula") {
    manaCost = "{1}{R}{W}"
    colorIdentity = "RW"
    typeLine = "Legendary Creature — Human Pilot Employee"
    power = 2
    toughness = 2
    oracleText = "At the beginning of combat on your turn, choose target nonland permanent you control. Until end of turn, it becomes a Vehicle artifact with base power and toughness each equal to its mana value, and it gains crew 2 and \"Crash Land — Whenever this Vehicle deals damage, roll a six-sided die. If the result is equal to this Vehicle's mana value, sacrifice this Vehicle, then it deals that much damage to any target.\""

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val permanent = target(TargetFilter.NonlandPermanent.youControl())
        val value = DynamicAmounts.manaValueOf(permanent)
        val crash = grantedTriggeredAbility {
            trigger = Triggers.self.dealsDamage(batch = true)
            val recipient = target(Targets.Any)
            val result = DynamicAmounts.storedNumber("roll")
            effect = Effects.RollDice(storeTotalAs = "roll") then
                Effects.If(
                    Conditions.CompareAmounts(result, ComparisonOperator.EQ, DynamicAmounts.sourceManaValue()),
                    Effects.SacrificeTarget(EffectTarget.Self) then Effects.DealDamage(result, recipient)
                )
        }
        effect = Effects.BecomeArtifact(
            target = permanent,
            subtypes = setOf("Vehicle"),
            colors = null,
            loseAllAbilities = false,
            duration = Duration.EndOfTurn
        ) then Effects.SetBasePowerAndToughness(value, value, permanent) then
            Effects.GrantCrew(2, permanent) then
            Effects.GrantTriggeredAbility(crash, permanent)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "164"
        artist = "Alexander Mokhov"
        imageUri = "https://cards.scryfall.io/normal/front/8/5/85e8bdd9-24a3-42f0-8b0c-dbc05be8fc20.jpg?1783920544"
        ruling("2022-10-07", "The Vehicle will retain any abilities it previously had, as well as gaining crew 2 and the ability to crash into stuff.")
        ruling("2022-10-07", "The target of Rex Nebula's ability will become a Vehicle artifact until end of turn. It will lose all of its previous card types and subtypes, but it will keep any supertypes (such as legendary) it previously had. If the target of Rex Nebula's ability is a creature, it will lose all creature types (such as Zombie) it had until end of turn, and becoming crewed will not cause it to regain those subtypes.")
        ruling("2022-10-07", "Captain Rex Nebula has received an update to its wording to clarify that the abilities it grants to the target nonland permanent last until end of turn. In addition, the Crash Land ability now causes the Vehicle to be sacrificed before it deals damage. The updated text appears above.")
        ruling("2022-10-07", "The Crash Land ability will trigger whenever the Vehicle deals any damage, not only combat damage.")
        ruling("2022-10-07", "The Crash Land ability will trigger once for each instance of damage, no matter how many players or permanents the Vehicle deals damage to. For example, if the Vehicle is blocked by two creatures and it deals damage to each of them at the same time, the Crash Land ability will trigger only once.")
    }
}
