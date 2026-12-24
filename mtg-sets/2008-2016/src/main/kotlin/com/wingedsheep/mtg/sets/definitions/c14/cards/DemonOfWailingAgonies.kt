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
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DemonOfWailingAgonies = card("Demon of Wailing Agonies") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Lieutenant — As long as you control your commander, this creature gets +2/+2 and has \"Whenever " +
        "this creature deals combat damage to a player, that player sacrifices a creature of their choice.\""

    keywords(Keyword.FLYING)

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
                    trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
                    effect = Effects.Sacrifice(GameObjectFilter.Creature, 1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
                    description = "Whenever this creature deals combat damage to a player, " +
                        "that player sacrifices a creature of their choice."
                },
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Dave Kendall"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ace249fc-0d05-4132-8c0c-4abdc3b42119.jpg?1783938871"
        ruling("2014-11-07", "Lieutenant abilities refer only to whether you control your commander, not any other player’s commander.")
        ruling("2014-11-07", "If you gain control of a creature with a lieutenant ability owned by another player, that ability will check to see if you control your commander and will apply if you do. It won’t check whether its owner controls their commander.")
        ruling("2014-11-07", "If you lose control of your commander, lieutenant abilities of creatures you control will immediately stop applying. If this causes a creature’s toughness to become less than or equal to the amount of damage marked on it, the creature will be destroyed.")
        ruling("2014-11-07", "If a triggered ability granted by a lieutenant ability triggers, and in response to that trigger you lose control of your commander (causing the lieutenant to lose that ability), that triggered ability will still resolve.")
        ruling("2014-11-07", "If Demon of Wailing Agonies deals combat damage to a player at the same time your commander is dealt lethal damage, the triggered ability will trigger and the player will sacrifice a creature.")
        ruling("2014-11-07", "Lieutenant abilities apply only if your commander is on the battlefield and under your control.")
    }
}
