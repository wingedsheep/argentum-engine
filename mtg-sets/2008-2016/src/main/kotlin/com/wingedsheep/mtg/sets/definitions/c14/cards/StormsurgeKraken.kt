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

val StormsurgeKraken = card("Stormsurge Kraken") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Kraken"
    power = 5
    toughness = 5
    oracleText = "Hexproof\n" +
        "Lieutenant — As long as you control your commander, this creature gets +2/+2 and has \"Whenever " +
        "this creature becomes blocked, you may draw two cards.\""

    keywords(Keyword.HEXPROOF)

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
                    trigger = Triggers.self.becomesBlocked()
                    effect = Effects.May(Effects.DrawCards(2), prompt = "Draw two cards?")
                    description = "Whenever this creature becomes blocked, you may draw two cards."
                },
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Svetlin Velinov"
        flavorText = "Most see krakens as wantonly violent, failing to notice their meticulous attention to detail when dismantling a vessel."
        imageUri = "https://cards.scryfall.io/normal/front/e/d/ed1c1121-593d-4780-a1d0-5fbd2c09a9f2.jpg?1783938871"
        ruling("2014-11-07", "If you lose control of your commander, lieutenant abilities of creatures you control will immediately stop applying. If this causes a creature’s toughness to become less than or equal to the amount of damage marked on it, the creature will be destroyed.")
        ruling("2014-11-07", "If you gain control of a creature with a lieutenant ability owned by another player, that ability will check to see if you control your commander and will apply if you do. It won’t check whether its owner controls their commander.")
        ruling("2014-11-07", "Lieutenant abilities apply only if your commander is on the battlefield and under your control.")
        ruling("2014-11-07", "Lieutenant abilities refer only to whether you control your commander, not any other player’s commander.")
        ruling("2014-11-07", "If a triggered ability granted by a lieutenant ability triggers, and in response to that trigger you lose control of your commander (causing the lieutenant to lose that ability), that triggered ability will still resolve.")
    }
}
