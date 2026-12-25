package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VeiledApparition = card("Veiled Apparition") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "When an opponent casts a spell, if this permanent is an enchantment, it becomes a 3/3 Illusion " +
        "creature with flying and \"At the beginning of your upkeep, sacrifice this creature unless you pay " +
        "{1}{U}.\""

    triggeredAbility {
        trigger = Triggers.anOpponent.casts()
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Enchantment)
        effect = Effects.BecomeCreature(
            power = 3, toughness = 3,
            creatureTypes = setOf("Illusion"),
            removeTypes = setOf("ENCHANTMENT"),
            keywords = setOf(Keyword.FLYING),
            duration = Duration.Permanent
        ) then Effects.GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.you.beginningOf(Step.UPKEEP),
                effect = Effects.PayOrSuffer(Costs.pay.Mana("{1}{U}"), Effects.SacrificeTarget(EffectTarget.Self))
            ),
            target = EffectTarget.Self,
            duration = Duration.Permanent
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "107"
        artist = "Andrew Robinson"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8f9ea09f-5017-423c-84ad-c332329992b3.jpg?1783946353"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2004-10-04", "You choose whether to pay or not on resolution. If not, then you sacrifice the creature. You can choose to not pay if you do not control the creature on resolution.")
        ruling("2004-10-04", "When it turns into a creature, it is no longer an enchantment.")
        ruling("2004-10-04", "It changes into a creature even if the spell is countered.")
        ruling("2004-10-04", "It triggers when the spell is cast, which means it becomes a creature before that spell resolves.")
    }
}
