package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FumikoTheLowblood = card("Fumiko the Lowblood") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Samurai"
    power = 3
    toughness = 2
    oracleText = "Fumiko has bushido X, where X is the number of attacking creatures. (Whenever this creature " +
        "blocks or becomes blocked, it gets +X/+X until end of turn.)\n" +
        "Creatures your opponents control attack each combat if able."

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked()
        effect = Effects.ModifyStats(
            DynamicAmounts.count(Player.Each, Zone.BATTLEFIELD, GameObjectFilter.Creature.attacking()),
            DynamicAmounts.count(Player.Each, Zone.BATTLEFIELD, GameObjectFilter.Creature.attacking()),
            EffectTarget.Self
        )
    }

    staticAbility {
        ability = MustAttack(GroupFilter(GameObjectFilter.Creature.opponentControls()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "104"
        artist = "Michael Sutfin"
        imageUri = "https://cards.scryfall.io/normal/front/4/8/482678b8-bce6-4847-9f43-1761d61645d8.jpg?1783944191"
        ruling("2005-02-01", "Fumiko's ability doesn't force tapped creatures or creatures with summoning sickness to attack.")
        ruling("2005-02-01", "Fumiko's ability doesn't force an opponent to pay for effects in order to be able to attack with their creatures (such as Ghostly Prison, for example).")
        ruling("2005-02-01", "X is variable. The bushido bonus is calculated each time Fumiko's bushido trigger resolves, based on the number of attackers at that time.")
    }
}
