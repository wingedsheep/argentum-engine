package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SpitefulSliver = card("Spiteful Sliver") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Sliver"
    power = 2
    toughness = 2
    oracleText = "Sliver creatures you control have \"Whenever this creature is dealt damage, it deals that much " +
        "damage to target player or planeswalker.\""

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.isDealtDamage()
                val t = target(Targets.PlayerOrPlaneswalker)
                effect = Effects.DealDamage(DynamicAmounts.triggerDamageAmount(), t)
            },
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype("Sliver").youControl())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "148"
        artist = "Johann Bodin"
        flavorText = "Victories against the hive are tragedies."
        imageUri = "https://cards.scryfall.io/normal/front/6/5/6506d58f-9825-4384-9012-1d037543fb59.jpg?1783933105"
        ruling("2019-06-14", "Damage dealt by the Sliver due to its triggered ability isn’t combat damage, even if it was combat damage that caused that ability to trigger.")
        ruling("2019-06-14", "If a Sliver is dealt damage by multiple sources at once (such as by two creatures blocking it), its ability triggers once and one target is dealt that much damage.")
        ruling("2019-06-14", "The ability granted by Spiteful Sliver will trigger even if the Sliver is dealt lethal damage. For example, if a 2/2 Sliver blocks a 7/7 creature, the Sliver’s ability will trigger and it will deal 7 damage.")
    }
}
