package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.Goaded
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HotPursuit = card("Hot Pursuit") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, suspect target creature an opponent controls. As long as this " +
        "enchantment remains on the battlefield, that creature is also goaded.\n" +
        "At the beginning of combat on your turn, if two or more players have lost the game, gain control " +
        "of all goaded and/or suspected creatures until end of turn. Untap them. They gain haste until end " +
        "of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.Suspect(t) then
            Effects.GrantStaticAbility(Goaded(GroupFilter.source()), t, duration = Duration.WhileSourceOnBattlefield(), gainsAbility = false)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        interveningIf = Conditions.CompareAmounts(DynamicAmounts.playersLost(), ComparisonOperator.GTE, 2)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.goaded() or GameObjectFilter.Creature.suspected()),
            Effects.GainControl(EffectTarget.IterationEntity, Duration.EndOfTurn) then
                Effects.Untap(EffectTarget.IterationEntity) then Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Michele Giorgi"
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bbba7b9f-d944-4987-b60d-34733382ec53.jpg?1783913044"
        ruling("2024-02-02", "Hot Pursuit’s second triggered ability causes you to gain control of all creatures that are goaded, suspected, or both. You don’t have to make any choices.")
        ruling("2024-02-02", "Being suspected isn’t a copiable value. If a permanent becomes a copy of a suspected creature, it won’t be suspected.")
        ruling("2024-02-02", "If a creature is already suspected, suspecting it again won’t have any effect.")
        ruling("2024-02-02", "If Hot Pursuit leaves the battlefield before its first triggered ability resolves, the target creature will become suspected, but it won’t become goaded at all.")
        ruling("2024-02-02", "When an effect suspects a creature, it becomes suspected. It gains menace and \"This creature can't block\" for as long as it’s suspected. It stays suspected until it leaves the battlefield or another effect causes it to no longer be suspected.")
        ruling("2024-02-02", "There’s no limit to the number of creatures that can be suspected simultaneously. Suspecting a new creature doesn’t cause other creatures to stop being suspected.")
        ruling("2024-02-02", "If a suspected creature loses all abilities, it will lose menace and \"This creature can't block\", but it won’t stop being suspected.")
    }
}
