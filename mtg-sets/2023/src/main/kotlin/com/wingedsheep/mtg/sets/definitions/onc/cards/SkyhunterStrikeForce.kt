package com.wingedsheep.mtg.sets.definitions.onc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SkyhunterStrikeForce = card("Skyhunter Strike Force") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Cat Knight"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Melee (Whenever this creature attacks, it gets +1/+1 until end of turn for each opponent you " +
        "attacked this combat.)\n" +
        "Lieutenant — As long as you control your commander, other creatures you control have melee."

    keywords(Keyword.FLYING)

    val opponents = DynamicAmounts.opponentsAttackedThisCombat()
    val melee = Effects.ModifyStats(opponents, opponents, EffectTarget.Self)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = melee
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(trigger = Triggers.self.attacks(), effect = melee, descriptionOverride = "Melee"),
            filter = GroupFilter.OtherCreaturesYouControl
        )
        condition = Conditions.YouControl(GameObjectFilter.Permanent.commander().ownedByYou())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Slawomir Maniak"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/beddac9b-e39c-4c7e-8ae7-0c3152178934.jpg?1783918156"
        ruling("2023-02-04", "Creatures that enter the battlefield attacking were never declared as attackers, so they won't count toward melee's effect. Similarly, if a creature with melee enters the battlefield attacking, melee won't trigger.")
        ruling("2023-02-04", "You determine the size of the bonus as the melee ability resolves. Count each opponent that you attacked with one or more creatures. It doesn't matter if the attacking creatures are still attacking or even if they are still on the battlefield. It also doesn't matter if the opponent you attacked is still in the game.")
        ruling("2023-02-04", "Melee will trigger if the creature with melee attacks a planeswalker. However, the effect counts only opponents (and not planeswalkers) that you attacked with a creature when determining the bonus.")
        ruling("2023-02-04", "It doesn't matter how many creatures you attacked a player with, only that you attacked a player with at least one creature. For example, if you attack one player with Skyhunter Strike Force and another player with five creatures, Skyhunter Strike Force will get +2/+2 until end of turn.")
    }
}
