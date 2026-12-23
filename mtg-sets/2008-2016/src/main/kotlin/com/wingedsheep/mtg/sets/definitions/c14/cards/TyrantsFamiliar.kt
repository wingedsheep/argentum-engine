package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TyrantsFamiliar = card("Tyrant's Familiar") {
    manaCost = "{5}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 5
    toughness = 5
    oracleText = "Flying, haste\n" +
        "Lieutenant — As long as you control your commander, this creature gets +2/+2 and has \"Whenever " +
        "this creature attacks, it deals 7 damage to target creature defending player controls.\""

    keywords(Keyword.FLYING, Keyword.HASTE)

    val lieutenant = Conditions.YouControl(GameObjectFilter.Permanent.commander().ownedByYou())

    staticAbility {
        ability = ConditionalStaticAbility(
            condition = lieutenant,
            ability = ModifyStats(2, 2, GroupFilter.source()),
        )
    }

    staticAbility {
        ability = ConditionalStaticAbility(
            condition = lieutenant,
            ability = GrantTriggeredAbility(
                filter = GroupFilter.source(),
                ability = grantedTriggeredAbility {
                    trigger = Triggers.self.attacks()
                    val creature = target(TargetFilter.Creature.defendingPlayerControls())
                    effect = Effects.DealDamage(7, creature)
                    description = "Whenever this creature attacks, it deals 7 damage to target creature defending player controls."
                },
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Todd Lockwood"
        flavorText = "Nothing escapes its gaze—or its breath."
        imageUri = "https://cards.scryfall.io/normal/front/1/5/1513760a-8bd1-4442-a12a-a639b305ad38.jpg?1783938866"
        ruling("2014-11-07", "If you lose control of your commander, lieutenant abilities of creatures you control will immediately stop applying. If this causes a creature’s toughness to become less than or equal to the amount of damage marked on it, the creature will be destroyed.")
        ruling("2014-11-07", "Lieutenant abilities refer only to whether you control your commander, not any other player’s commander.")
        ruling("2014-11-07", "If a triggered ability granted by a lieutenant ability triggers, and in response to that trigger you lose control of your commander (causing the lieutenant to lose that ability), that triggered ability will still resolve.")
        ruling("2014-11-07", "If you gain control of a creature with a lieutenant ability owned by another player, that ability will check to see if you control your commander and will apply if you do. It won’t check whether its owner controls their commander.")
        ruling("2014-11-07", "Lieutenant abilities apply only if your commander is on the battlefield and under your control.")
    }
}
