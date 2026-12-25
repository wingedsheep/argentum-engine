package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LegolassQuickReflexes = card("Legolas's Quick Reflexes") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Split second (As long as this spell is on the stack, players can't cast spells or activate " +
        "abilities that aren't mana abilities.)\n" +
        "Untap target creature. Until end of turn, it gains reach, hexproof, and \"Whenever this creature " +
        "becomes tapped, it deals damage equal to its power to up to one target creature.\""

    keywords(Keyword.SPLIT_SECOND)

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Untap(t) then Effects.GrantKeyword(Keyword.REACH, t) then
            Effects.GrantKeyword(Keyword.HEXPROOF, t) then Effects.GrantTriggeredAbility(
                grantedTriggeredAbility {
                    trigger = Triggers.self.becomesTapped()
                    val victim = target(TargetFilter.Creature, optional = true)
                    effect = Effects.DealDamage(DynamicAmounts.powerOf(EffectTarget.Self), victim)
                },
                t
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "493"
        artist = "Jason Rainville"
        imageUri = "https://cards.scryfall.io/normal/front/8/5/851c0167-04ba-4d15-b0fa-c211bd8826f1.jpg?1783914204"
        ruling("2023-11-03", "Players may turn face-down creatures face up while a spell with split second is on the stack.")
        ruling("2023-11-03", "After a spell with split second resolves (or otherwise leaves the stack), players may again cast spells and activate abilities before the next object on the stack resolves.")
        ruling("2023-11-03", "Casting a spell with split second won't affect spells and abilities that are already on the stack.")
        ruling("2023-11-03", "If the resolution of a triggered ability involves casting a spell, that spell can't be cast if a spell with split second is on the stack.")
        ruling("2023-11-03", "Players still get priority while a spell with split second is on the stack; their options are just limited to mana abilities and certain special actions.")
        ruling("2023-11-03", "Split second doesn't stop triggered abilities from triggering, such as that of Chalice of the Void. If one does, its controller puts it on the stack and chooses targets for it, if any. Those abilities will resolve as normal.")
    }
}
