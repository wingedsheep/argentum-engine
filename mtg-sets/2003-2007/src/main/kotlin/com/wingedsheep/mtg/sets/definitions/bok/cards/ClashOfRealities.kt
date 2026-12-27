package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ClashOfRealities = card("Clash of Realities") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "All Spirits have \"When this permanent enters, you may have it deal 3 damage to target non-Spirit creature.\"\n" +
        "Non-Spirit creatures have \"When this creature enters, you may have it deal 3 damage to target Spirit creature.\""

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.enters()
                val creature = target(TargetFilter(GameObjectFilter.Creature.notSubtype(Subtype("Spirit"))))
                effect = Effects.May(Effects.DealDamage(3, creature))
            },
            filter = GroupFilter(GameObjectFilter.Permanent.withSubtype("Spirit"))
        )
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.enters()
                val creature = target(TargetFilter(GameObjectFilter.Creature.withSubtype("Spirit")))
                effect = Effects.May(Effects.DealDamage(3, creature))
            },
            filter = GroupFilter(GameObjectFilter.Creature.notSubtype(Subtype("Spirit")))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "97"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/064dcfb2-6088-49c9-89b2-88d63c9add53.jpg?1783944191"
        ruling("2005-02-01", "Creatures with no creature type are non-Spirit creatures.")
        ruling("2005-02-01", "Clash of Realities's abilities apply as each creature enters and gives them an \"enters\" ability.")
    }
}
