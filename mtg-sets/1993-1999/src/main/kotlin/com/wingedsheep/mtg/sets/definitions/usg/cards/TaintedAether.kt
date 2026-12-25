package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TaintedAether = card("Tainted Aether") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature enters, its controller sacrifices a creature or land of their choice."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).enters()
        effect = Effects.Sacrifice(GameObjectFilter.Creature or GameObjectFilter.Land, 1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "161"
        artist = "Thomas M. Baxa"
        flavorText = "Gix despised the sylvan morass. The gouge that the portal had torn in the forest was the only pleasing sight."
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d1dd33a1-1603-4368-9c32-e4c9fd6ecd08.jpg?1783946337"
        ruling("2004-10-04", "If the creature changes controllers before this ability resolves, its new controller has to sacrifice something.")
        ruling("2004-10-04", "If more than one of these is on the battlefield, the controller sacrifices a creature for each one of these.")
        ruling("2004-10-04", "If the controller has no other lands or creatures on the battlefield, they must sacrifice the creature that just entered.")
        ruling("2004-10-04", "Tainted Aether's controller is the one that controls its triggered ability, but the controller of the creature that entered chooses what creature they sacrifice during resolution.")
    }
}
