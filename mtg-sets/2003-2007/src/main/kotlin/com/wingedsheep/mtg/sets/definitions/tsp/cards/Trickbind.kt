package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Trickbind — Time Spiral #88
 * {1}{U}
 * Instant
 * Split second
 * Counter target activated or triggered ability. If a permanent's ability is countered this way,
 * activated abilities of that permanent can't be activated this turn. (Mana abilities can't be
 * targeted.)
 *
 * "That permanent" is [EffectTarget.SourceOfAbility]: the permanent the targeted ability came
 * from, naming nothing when the ability came from a card in a hand or graveyard or its source has
 * left the battlefield. The lock is Deadlock Trap's shape — [PreventActivatedAbilities] over the
 * permanent itself until end of turn, which covers its mana abilities too (2006-09-25 ruling) —
 * granted **before** the counter, while the ability is still on the stack to read its source.
 */
val Trickbind = card("Trickbind") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Split second (As long as this spell is on the stack, players can't cast spells or activate " +
        "abilities that aren't mana abilities.)\n" +
        "Counter target activated or triggered ability. If a permanent's ability is countered this way, " +
        "activated abilities of that permanent can't be activated this turn. (Mana abilities can't be targeted.)"

    keywords(Keyword.SPLIT_SECOND)

    spell {
        target(TargetFilter.ActivatedOrTriggeredAbilityOnStack)
        effect = Effects.GrantStaticAbility(
            ability = PreventActivatedAbilities(GameObjectFilter.Permanent.sourceItself()),
            target = EffectTarget.SourceOfAbility(),
            duration = Duration.EndOfTurn,
            gainsAbility = false,
        ) then
            Effects.CounterAbility()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "88"
        artist = "John Zeleznik"
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f2e58ff2-dea3-42b3-8c22-3e6202a7d433.jpg?1783943238"
    }
}
